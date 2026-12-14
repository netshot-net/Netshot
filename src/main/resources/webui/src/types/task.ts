export enum TaskScheduleType {
  Asap = "ASAP",
  At = "AT",
  Hourly = "HOURLY",
  Daily = "DAILY",
  Weekly = "WEEKLY",
  Monthly = "MONTHLY",
}

export enum SchedulePriority {
  Low = 3,
  Normal = 5,
  High = 8,
}

export enum TaskType {
  TakeSnapshot = "TAKE_SNAPSHOT",
  TakeGroupSnapshot = "TAKE_GROUP_SNAPSHOT",
  RunDiagnostic = "RUN_DIAGNOSTICS",
  RunGroupDiagnostic = "RUN_GROUP_DIAGNOSTICS",
  CheckCompliance = "CHECK_COMPLIANCE",
  CheckGroupCompliance = "CHECK_GROUP_COMPLIANCE",
  CheckGroupSoftware = "CHECK_GROUP_SOFTWARE",
  ScanSubnets = "SCAN_SUBNETS",
  RunDeviceScript = "RUN_DEVICE_SCRIPT",
  RunDeviceGroupScript = "RUN_DEVICE_GROUP_SCRIPT",
  PurgeDatabase = "PURGE_DATABASE",
  DiscoverDeviceType = "DISCOVER_DEVICE_TYPE",
}

export enum TaskStatus {
  Cancelled = "CANCELLED",
  Delayed = "DELAYED",
  Failure = "FAILURE",
  New = "NEW",
  Running = "RUNNING",
  Scheduled = "SCHEDULED",
  Success = "SUCCESS",
  Waiting = "WAITING",
}

export enum TaskScheduleMode {
  Parallel = "PARALLEL",
  Sequential = "SEQUENTIAL",
}
