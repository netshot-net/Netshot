import type {
  Device,
  DeviceBrief,
  DeviceDriver,
} from "@/types"
import { TaskType } from "@/types"
import { Schemas, client, list, listAll, ListParams, patch } from "./client"

type Task = Schemas["Task"]

/** The scheduling options of a task, as the schedule form gives them. */
export type ScheduleOptions = {
  scheduleType: string
  scheduleReference: number
  scheduleFactor: number
  schedulePriority: number
  scheduleMode?: string
  stopOnFailure?: boolean
}

/** The ETag (If-Match value) of an object at a revision. */
export function etagOf(revision: number | null | undefined) {
  return revision === null || revision === undefined ? undefined : `"${revision}"`
}

/** The body of a scheduled action. */
export function scheduleBody(schedule?: Partial<ScheduleOptions>, group = false) {
  if (!schedule) {
    return {}
  }
  return {
    scheduleType: schedule.scheduleType,
    scheduleReference: schedule.scheduleReference ? new Date(schedule.scheduleReference) : undefined,
    scheduleFactor: schedule.scheduleFactor,
    priority: schedule.schedulePriority,
    ...(group ? { scheduleMode: schedule.scheduleMode, stopOnFailure: schedule.stopOnFailure } : {}),
  }
}

async function getOne<R>(path: string, params?: ListParams) {
  const result = await client.get<R>(path, { queryParams: params })
  return result as R
}

/** A page of the devices matching a query, in their brief view. */
async function search(payload: { query: string; limit?: number } & ListParams) {
  return list<DeviceBrief>("/devices", { sort: "name", ...payload })
}

async function getById(id: number) {
  return getOne<Device>(`/devices/${id}`)
}

async function create(payload: Schemas["DeviceCreationRequest"]) {
  return (await client.post<Task, Schemas["DeviceCreationRequest"]>("/devices", payload)) as Task
}

/** Changes some properties of a device (JSON merge patch), if it is still at the given revision. */
async function update(id: number, changes: Partial<Schemas["DeviceRequest"]>, revision?: number | null) {
  return patch<Device, Partial<Schemas["DeviceRequest"]>>(`/devices/${id}`, changes, etagOf(revision))
}

async function remove(id: number) {
  await client.delete(`/devices/${id}`)
}

async function postAction<B>(path: string, body: B) {
  return (await client.post<Task, B>(path, body)) as Task
}

/**
 * Takes a snapshot of devices: a task per device action, or a group task for several devices.
 */
async function takeSnapshot(
  ids: number[],
  options: { runDiagnostics: boolean; checkCompliance: boolean; debugEnabled: boolean },
  schedule?: Partial<ScheduleOptions>
) {
  const { debugEnabled, ...parameters } = options
  if (ids.length === 1) {
    return postAction(`/devices/${ids[0]}/snapshot`, { ...parameters, debugEnabled, ...scheduleBody(schedule) })
  }
  return createTask(TaskType.TakeGroupSnapshot, ids, parameters, schedule, debugEnabled)
}

async function checkCompliance(ids: number[], schedule?: Partial<ScheduleOptions>) {
  if (ids.length === 1) {
    return postAction(`/devices/${ids[0]}/check-compliance`, { ...scheduleBody(schedule) })
  }
  return createTask(TaskType.CheckGroupCompliance, ids, {}, schedule)
}

async function runDiagnostics(ids: number[], options: { checkCompliance: boolean }, schedule?: Partial<ScheduleOptions>) {
  if (ids.length === 1) {
    return postAction(`/devices/${ids[0]}/run-diagnostics`, { ...options, ...scheduleBody(schedule) })
  }
  return createTask(TaskType.RunGroupDiagnostic, ids, options, schedule)
}

async function runScript(
  ids: number[],
  options: {
    script: string
    driver: string
    userInputValues: Record<string, string>
    /** Where to read the values of secret inputs from (Vault references), by input name. */
    secretInputs: Record<string, { vaultInstance: number; path: string }>
    runSnapshot: boolean
    runDiagnostics: boolean
    checkCompliance: boolean
    debugEnabled: boolean
  },
  schedule?: Partial<ScheduleOptions>
) {
  const { debugEnabled, ...parameters } = options
  if (ids.length === 1) {
    return postAction(`/devices/${ids[0]}/run-script`, { ...parameters, debugEnabled, ...scheduleBody(schedule) })
  }
  return createTask(TaskType.RunDeviceGroupScript, ids, parameters, schedule, debugEnabled)
}

/** Creates a task on a list of devices (a group task whose children are the per-device tasks). */
async function createTask(
  type: TaskType,
  deviceList: number[],
  parameters: Record<string, unknown>,
  schedule?: Partial<ScheduleOptions>,
  debugEnabled = false
) {
  const body = { type, deviceList, parameters, debugEnabled, ...scheduleBody(schedule, true) }
  return (await client.post<Task, typeof body>("/tasks", body)) as Task
}

async function getAllFamilies() {
  return listAll<Schemas["DeviceFamily"]>("/device-families")
}

async function getAllPartNumbers() {
  return listAll<Schemas["PartNumber"]>("/part-numbers")
}

async function getAllSoftwareVersions() {
  return listAll<Schemas["SoftwareVersion"]>("/software-versions")
}

async function getAllTags() {
  return listAll<Schemas["DeviceTag"]>("/device-tags")
}

async function getAllTypes() {
  return listAll<DeviceDriver>("/device-drivers", { view: "full" })
}


export default {
  search,
  getById,
  create,
  update,
  remove,
  takeSnapshot,
  checkCompliance,
  runDiagnostics,
  runScript,
  getAllFamilies,
  getAllPartNumbers,
  getAllSoftwareVersions,
  getAllTags,
  getAllTypes,
}
