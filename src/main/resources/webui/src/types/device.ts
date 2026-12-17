import type { Schemas } from "@/api/client"

export enum DeviceStatus {
  Production = "INPRODUCTION",
  Disabled = "DISABLED",
  PreProduction = "PREPRODUCTION",
}

export enum DeviceSoftwareLevel {
  GOLD = "GOLD",
  SILVER = "SILVER",
  BRONZE = "BRONZE",
  NON_COMPLIANT = "NON-COMPLIANT",
  UNKNOWN = "UNKNOWN",
}

export enum DeviceNetworkClass {
  Firewall = "FIREWALL",
  LoadBalancer = "LOADBALANCER",
  Router = "ROUTER",
  Server = "SERVER",
  Switch = "SWITCH",
  SwitchRouter = "SWITCHROUTER",
  AccessPoint = "ACCESSPOINT",
  WirelessController = "WIRELESSCONTROLLER",
  ConsoleServer = "CONSOLESERVER",
  Unknown = "UNKNOWN",
  VoiceGateway = "VOICEGATEWAY",
}

export enum DeviceAddressUsage {
  Primary = "Primary",
}

export type DeviceOwnerGroup = {
  changeDate: number
  id: number
  name: string
  folder: string
  hiddenFromReports: boolean
  type: string
}

export type DeviceAttribute = Schemas["DeviceAttribute"]

export enum SshHostKeyVerification {
  TrustAny = "TRUST_ANY",
  TrustKnown = "TRUST_KNOWN",
}

export enum HttpsCaTrustMode {
  TrustAny = "TRUST_ANY",
  SystemTruststore = "SYSTEM_TRUSTSTORE",
  CustomCa = "CUSTOM_CA",
}

export enum DeviceComplianceResultType {
  Conforming = "CONFORMING",
  NonConforming = "NONCONFORMING",
  Disabled = "DISABLED",
  Exempted = "EXEMPTED",
  InvalidRule = "INVALIDRULE",
  NotApplication = "NOTAPPLICABLE",
}

export enum DeviceAttributeType {
  Numeric = "NUMERIC",
  Text = "TEXT",
  LongText = "LONGTEXT",
  Date = "DATE",
  Binary = "BINARY",
  BinaryFile = "BINARYFILE",
}

export enum DeviceAttributeLevel {
  Device = "DEVICE",
  Config = "CONFIG",
}

export type DeviceAttributeDefinition = {
  name: string
  checkable: boolean
  comparable: boolean
  dump: boolean
  level: DeviceAttributeLevel
  postDump: string
  postLineDump: string
  preDump: string
  preLineDump: string
  searchable: boolean
  title: string
  type: DeviceAttributeType
}

export enum DriverProtocol {
  Ssh = "SSH",
  Telnet = "TELNET",
  SnmpV1 = "SNMP_V1",
  SnmpV2c = "SNMP_V2C",
  SnmpV3 = "SNMP_V3",
  Http = "HTTP",
  Https = "HTTPS",
}

export type DeviceAccessDefinition = {
  name: string
  protocol: DriverProtocol
  description?: string
  defaultPort: number
  group: string
  priority: number
}

export enum DriverOptionType {
  Text = "TEXT",
  Boolean = "BOOLEAN",
}

export type DeviceOptionDefinition = {
  name: string
  title: string
  type: DriverOptionType
  choices?: string[]
  defaultValue?: string | boolean
}

/** A device in its full view. */
export type Device = Omit<Schemas["Device"], "status" | "networkClass" | "softwareLevel"> & {
  id: number
  name: string
  mgmtAddress: string
  // The enums of the UI have the values of the API
  status: DeviceStatus
  networkClass: DeviceNetworkClass
  softwareLevel: DeviceSoftwareLevel
}

/** A device in its brief view: what a list gives by default, and a reference to a device. */
export type DeviceBrief = Pick<Device, keyof Schemas["DeviceBrief"]>

/** What the lists of devices to act on (bulk actions, pickers) show and need: any view of a device has it. */
export type DeviceItem = Pick<Device, "id" | "name" | "mgmtAddress" | "status" | "family" | "networkClass" | "driver">

export type DeviceModule = Schemas["DeviceModule"] & { id: number }
export type DeviceInterface = Schemas["DeviceInterface"] & { id: number }
export type DeviceAccess = Schemas["DeviceAccess"]
export type DeviceFamily = Schemas["DeviceFamily"]
export type DeviceTag = Schemas["DeviceTag"]
export type DeviceComplianceResult = Schemas["DeviceComplianceResult"]

/** The loaded drivers: the enums of the UI have the values of the API. */
export type DeviceDriver = Omit<Schemas["DeviceDriver"], "attributes" | "accesses" | "options" | "protocols"> & {
  name: string
  description: string
  protocols: DriverProtocol[]
  attributes: DeviceAttributeDefinition[]
  accesses: DeviceAccessDefinition[]
  options: DeviceOptionDefinition[]
}
