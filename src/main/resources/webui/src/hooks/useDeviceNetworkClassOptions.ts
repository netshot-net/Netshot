import { DeviceNetworkClass } from "@/types"
import { createOptionHook } from "./createOptionHook"
import { tKey } from "@/i18n/tKey"

export const useDeviceNetworkClassOptions = createOptionHook([
  { label: tKey("device.class.firewall"), value: DeviceNetworkClass.Firewall },
  { label: tKey("device.class.loadBalancer"), value: DeviceNetworkClass.LoadBalancer },
  { label: tKey("device.class.router"), value: DeviceNetworkClass.Router },
  { label: tKey("common.server"), value: DeviceNetworkClass.Server },
  { label: tKey("device.class.switch"), value: DeviceNetworkClass.Switch },
  { label: tKey("device.class.switchRouter"), value: DeviceNetworkClass.SwitchRouter },
  { label: tKey("device.class.accessPoint"), value: DeviceNetworkClass.AccessPoint },
  { label: tKey("device.class.wirelessController"), value: DeviceNetworkClass.WirelessController },
  { label: tKey("device.class.consoleServer"), value: DeviceNetworkClass.ConsoleServer },
  { label: tKey("device.class.voiceGateway"), value: DeviceNetworkClass.VoiceGateway },
  { label: tKey("common.unknownLabel"), value: DeviceNetworkClass.Unknown },
])
