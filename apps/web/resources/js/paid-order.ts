export type Kitchen={id:string;name:string;categories:string[]}
export type PaidOrder={
  id:string; mode:'dine_in'|'take_away'; total:string; change?:string; tender:string
  lines:{name:string;quantity:number;category:string;amount?:string}[]
}

export function documents(order:PaidOrder,kitchens:Kitchen[],copy=false) {
  const header=[...(copy?['SALINAN / COPY']:[]),order.mode==='take_away'?'TAKE AWAY':'DINE IN',order.id]
  const checklist=(lines:PaidOrder['lines'])=>lines.map(line=>'[ ] '+line.quantity+'x '+line.name)
  const bill=['oneQay',...header,...order.lines.map(l=>l.quantity+'x '+l.name+' '+(l.amount??'')),
    order.tender,'TOTAL '+order.total,...(order.change?['KEMBALI '+order.change]:[])]
  const jobs=[{key:'',name:'Kasir',pages:[bill,['CHECKLIST ORDER',...header,...checklist(order.lines)]]}]
  for(const kitchen of kitchens) {
    const lines=order.lines.filter(line=>kitchen.categories.includes(line.category))
    if(lines.length) jobs.push({key:kitchen.id,name:kitchen.name,pages:[[kitchen.name,...header,...checklist(lines)]]})
  }
  return jobs
}

export function encodeTickets(pages:string[][],cut:boolean,mm=58) {
  const encoder=new TextEncoder()
  const columns=mm===80?48:32
  const output:number[]=[]
  for(const page of pages) {
    output.push(27,64)
    for(const line of page) {
      const clean=line.normalize('NFKD').replace(/[^ -~]/g,'?')
      for(let i=0;i<clean.length;i+=columns) output.push(...encoder.encode(clean.slice(i,i+columns)),10)
    }
    output.push(10,10,10)
    if(cut) output.push(29,86,66,0)
  }
  return Uint8Array.from(output)
}
