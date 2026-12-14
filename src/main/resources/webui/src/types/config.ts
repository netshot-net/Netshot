import type { Schemas } from "@/api/client"
import { DeviceNetworkClass } from "./device"

export type ConfigNumericAttribute = Schemas["ConfigNumericAttribute"]
export type ConfigTextAttribute = Schemas["ConfigTextAttribute"]
export type ConfigLongTextAttribute = Schemas["ConfigLongTextAttribute"]
export type ConfigBinaryAttribute = Schemas["ConfigBinaryAttribute"]
export type ConfigBinaryFileAttribute = Schemas["ConfigBinaryFileAttribute"]

export type ConfigAttribute =
  | ConfigNumericAttribute
  | ConfigTextAttribute
  | ConfigLongTextAttribute
  | ConfigBinaryAttribute
  | ConfigBinaryFileAttribute

/** A configuration of a device (the attributes are only there in the full view). */
export type Config = Omit<Schemas["Config"], "attributes"> & { id: number; changeDate: Date; attributes?: ConfigAttribute[] }

export type LightConfig = {
  id: number
  deviceName: string
  deviceId: number
  changeDate: number
  author: string
  deviceNetworkClass: DeviceNetworkClass
}
