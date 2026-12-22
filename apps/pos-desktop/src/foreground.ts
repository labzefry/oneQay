import { invoke as nativeInvoke } from '@tauri-apps/api/core'
import { activity, activityLabel } from '../../../packages/ui-theme/activity'

// Health checks, background sync and idle timers must not interrupt the cashier.
const silent = new Set(['activity', 'security_status', 'check_update', 'app_version', 'workspace'])
export const invoke: typeof nativeInvoke = async (command, args, options) => {
  if (silent.has(command) || (command === 'synchronize' && !(args && 'refresh' in args && args.refresh))) {
    return nativeInvoke(command, args, options)
  }
  const sale = command === 'commit' && args && 'kind' in args && args.kind === 'sale'
  const end = activity.begin(activityLabel(sale ? 'sale' : command, 'POST'))
  try { return await nativeInvoke(command, args, options) }
  finally { end() }
}
