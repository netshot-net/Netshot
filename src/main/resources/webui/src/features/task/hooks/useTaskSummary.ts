import api from "@/api"
import { useAuth } from "@/contexts"
import { Level, TaskStatus } from "@/types"
import { useQuery } from "@tanstack/react-query"
import { QUERIES } from "../constants"

/**
 * Fetches the live task counters (count by status, thread pool size). Since
 * RUNNING/WAITING/SCHEDULED are inherently "right now" values, this is
 * unaffected by the selected time range. The thread pool size is a statistic
 * of the task manager service, which only the administrators can read (null
 * for the others).
 */
export function useTaskSummary() {
  const isAdmin = (useAuth().user?.level ?? 0) >= Level.Admin
  const { data, isPending, isFetching } = useQuery({
    queryKey: [QUERIES.TASK_SUMMARY],
    queryFn: async () => api.task.getStatusCounts(),
  })
  const { data: threadCount } = useQuery({
    queryKey: [QUERIES.TASK_SUMMARY, "threads"],
    queryFn: async () => api.task.getThreadCount(),
    enabled: isAdmin,
  })

  return {
    countByStatus: (data?.countByStatus ?? {}) as Partial<Record<TaskStatus, number>>,
    threadCount: threadCount ?? null,
    isPending,
    isFetching,
  }
}
