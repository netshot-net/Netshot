import { DeviceSoftwareLevel, DeviceDriver } from "@/types"

export type RuleForm = {
  name: string
  enabled: boolean
  script: string
  text: string
  regExp: boolean
  context: string
  driver: DeviceDriver["name"] | null
  field: string | null
  anyBlock: string
  matchAll: boolean
  invert: string
  normalize: boolean
}

export type SoftwareRuleFormValues = {
  driver: DeviceDriver["name"] | null
  family: string
  familyRegExp: boolean
  targetGroup: number | null
  level: DeviceSoftwareLevel
  partNumber: string
  partNumberRegExp: boolean
  softwareVersion: string
  softwareVersionRegExp: boolean
}

export type HardwareRuleFormValues = {
  driver: DeviceDriver["name"] | null
  eolDate: number | undefined
  eosDate: number | undefined
  family: string
  familyRegExp: boolean
  partNumber: string
  partNumberRegExp: boolean
  targetGroup: number | null
}
