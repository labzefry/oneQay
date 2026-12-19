// Author by Lab | zefry. Online-only QR settlement; no offline replay or local payment queue.
use crate::*;

#[tauri::command]
pub async fn menu_order(
    state: State<'_, Shared>,
    security: State<'_, auth::Security>,
    action: String,
    input: Value,
    service_mode: Option<String>,
) -> Result<Value> {
    if !matches!(action.as_str(), "lookup" | "quote" | "settle" | "cancel" | "member-lookup" | "member-register")
        || !input.is_object() || input.to_string().len() > 16384
    {
        return Err("POS_MENU_REQUEST_INVALID".into());
    }
    let db = state.inner().clone();
    let sec = security.inner().clone();
    background(move || {
        let store = locked(&db)?;
        auth::require(&sec, &store, true)?;
        if action == "settle" && !store.pending().map_err(safe)?.is_empty() {
            return Err("POS_MENU_SHIFT_SYNC_REQUIRED".into());
        }
        let (_, token) = credential(&store)?;
        // Use the pinned first-party server. Neither URL nor credentials come from the webview.
        let path = format!("v3/menu-orders/{action}");
        let mut response = auth::request_authenticated(&store,&sec,&path,&token,Some(input))?;
        if action == "settle" {
            // Settlement is final. Device errors must never turn this into a payment retry.
            if response["settlement"]["replayed"] != false
                || print_paid(&store, &response["settlement"]["print"], service_mode.as_deref()).is_err()
            {
                response["print_warning"] = json!("PRINT_CHECK_OUTPUT");
            }
        }
        Ok(response)
    })
    .await
}

fn print_paid(store: &Store, ticket: &Value, mode: Option<&str>) -> Result<()> {
    let snapshot = store.snapshot().map_err(safe)?.ok_or("PRINT_NO_SESSION")?;
    let mut receipt = ticket.clone();
    let lines = receipt["lines"].as_array_mut().ok_or("PRINT_NO_LINES")?;
    for item in lines {
        if let Some(product) = snapshot.catalog.iter().find(|p| item["product_id"].as_str() == Some(p.id.as_str())) {
            item["category"] = json!(product.category);
        }
    }
    receipt["business"] = json!(snapshot.business_name);
    receipt["cashier"] = json!(snapshot.cashier_name);
    receipt["service_mode"] = json!(mode.unwrap_or("dine_in"));
    receipt["footer"] = snapshot.settings["footer"].clone();
    let printer = store.printer().map_err(safe)?;
    let mut failed = false;
    if printer.auto_print {
        let bytes = sale_documents(&receipt, printer.paper_mm, printer.cutter);
        failed = hardware::send(&printer,&bytes).is_err();
    }
    let bindings = store.workspace().map_err(safe)?.kitchen_printers;
    for kitchen in snapshot.settings["kitchens"].as_array().into_iter().flatten() {
        let id = kitchen["id"].as_str().unwrap_or("");
        if bindings[id]["auto_print"] != true { continue; }
        let station:PrinterSettings = serde_json::from_value(bindings[id].clone())
            .map_err(|_| "PRINT_INVALID_STATION")?;
        let items:Vec<Value> = receipt["lines"].as_array().into_iter().flatten()
            .filter(|item| kitchen["categories"].as_array().is_some_and(|cats| cats.contains(&item["category"])))
            .cloned().collect();
        if items.is_empty() { continue; }
        let mut order = receipt.clone();
        order["kitchen"] = kitchen["name"].clone();
        order["lines"] = json!(items);
        let bytes = oneqay_pos_core::kitchen_bytes(&order,station.paper_mm);
        failed |= hardware::send(&station,&oneqay_pos_core::finish_ticket(bytes,station.cutter)).is_err();
    }
    if failed { Err("PRINT_CHECK_OUTPUT".into()) } else { Ok(()) }
}
