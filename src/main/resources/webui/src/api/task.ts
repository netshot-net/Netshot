import { TaskStatus } from "@/types"
import { client, list, ListParams, Schemas } from "./client"
import { getStats } from "./stats"

export type Task = Schemas["Task"]
export type TaskRequest = Schemas["TaskRequest"]

/**
 * The properties a task list needs. The brief view only has the type, the status and the dates; these ones keep the answer to the
 * light summary of the tasks (without the log, the parameters and the next execution).
 */
export const TASK_LIST_FIELDS =
  "type,status,target,creator,comments,device,group,parentTask,childOrder,priority,scheduleType,scheduleFactor,scheduleReference,executionDate,changeDate"

async function getAll(params: ListParams = {}) {
  return list<Task>("/tasks", { fields: TASK_LIST_FIELDS, ...params })
}

async function getById(id: number) {
  return (await client.get<Task>(`/tasks/${id}`)) as Task
}

async function createTask(request: TaskRequest) {
  return (await client.post<Task, TaskRequest>("/tasks", request)) as Task
}

/** Cancels a scheduled task, or requests the cancellation of a running one (409 if it can't be cancelled). */
async function cancel(id: number) {
  return (await client.post<Task, undefined>(`/tasks/${id}/cancel`, undefined)) as Task
}

/** The number of tasks by status, every status included (for the children of a task if given). */
async function getStatusCounts(parentTask?: number) {
  const stats = await getTaskStats<{ status: TaskStatus }>({ groupBy: "status", parentTask })
  const countByStatus = Object.fromEntries(Object.values(TaskStatus).map((status) => [status, 0])) as Record<
    TaskStatus,
    number
  >
  for (const row of stats.results) {
    countByStatus[row.status] = row.count
  }
  return { countByStatus }
}

/** The size of the task thread pool: a statistic of the task manager service (administrators only), null if unknown. */
async function getThreadCount() {
  const services = await list<Schemas["Service"]>("/system/services")
  const threads = services.results.find((service) => service.name === "task-manager")?.stats?.threads
  return typeof threads === "number" ? threads : null
}

/** Counts the tasks (see getStats), with the filters of the task list. */
async function getTaskStats<R extends Record<string, unknown> = Record<string, unknown>>(params: ListParams = {}) {
  return getStats<R & { count: number; start?: Date }>("/tasks/stats", params)
}

export default {
  getAll,
  getById,
  createTask,
  cancel,
  getStatusCounts,
  getThreadCount,
  getStats: getTaskStats,
}
