import { EmptyResult, Tooltip, VirtualizedDataTable } from "@/components"
import TaskStatusBadge from "./TaskStatusBadge"
import TaskDialog from "./TaskDialog"
import { useCustomDialog, useDialogStore } from "@/dialog"
import { DeviceBadge, DeviceGroupBadge } from "@/components/entity"
import { useLocalization } from "@/i18n"
import { Task } from "@/api/task"
import { TaskScheduleType, TaskStatus, TaskType } from "@/types"
import { Icon, Skeleton, Stack, Text } from "@chakra-ui/react"
import { createColumnHelper } from "@tanstack/react-table"
import { useMemo } from "react"
import { useTranslation } from "react-i18next"
import { LuRepeat } from "react-icons/lu"
import { Link } from "react-router"
import { SCHEDULE_UNIT_KEY, TASK_TYPE_ICONS } from "../constants"
import { useTaskTreeModeStore } from "../stores/useTaskTreeModeStore"
import { buildTaskTree, computeNextExecutionDate, isRepeatingSchedule, TaskTreeRow } from "../utils"
import { tKey } from "@/i18n/tKey"

const columnHelper = createColumnHelper<TaskTreeRow<Task>>()

const TREE_INDENT_PX = 10

export type TaskTableProps = {
  rows: Task[]
  isPending: boolean
  onBottomReached?(): void
  showTarget?: boolean
  showCreator?: boolean
  showComments?: boolean
  emptyDescription?: string
  // Called right before a task row is opened, e.g. to close dialogs that should
  // no longer be visible once the clicked task's dialog takes over (see TaskChildrenDialog).
  // May return a promise, which is awaited before the task's dialog opens.
  onBeforeOpenTask?(): void | Promise<void>
}

export default function TaskTable(props: TaskTableProps) {
  const {
    rows,
    isPending,
    onBottomReached,
    showTarget = true,
    showCreator = true,
    showComments = true,
    emptyDescription,
    onBeforeOpenTask,
  } = props
  const { t } = useTranslation()
  const { formatShortDateTime: formatDateTime } = useLocalization()
  const dialog = useCustomDialog()
  const removeAllDialogs = useDialogStore((state) => state.removeAll)
  const treeMode = useTaskTreeModeStore((state) => state.treeMode)

  const displayRows = useMemo(
    () => (treeMode ? buildTaskTree(rows) : rows.map((row) => ({ ...row, depth: 0 }))),
    [rows, treeMode]
  )

  async function openTask(id: number) {
    await onBeforeOpenTask?.()
    dialog.open(<TaskDialog id={id} />)
  }

  const columns = useMemo(
    () => [
      columnHelper.accessor("type", {
        cell: (info) => {
          const { depth } = info.row.original

          return (
            <Stack direction="row" gap="2" alignItems="center" pl={`${depth * TREE_INDENT_PX}px`}>
              <Icon size="sm" flexShrink={0}>
                {TASK_TYPE_ICONS[info.getValue() as TaskType]}
              </Icon>
              <Text>{t(`task.type.${info.getValue() as TaskType}`)}</Text>
            </Stack>
          )
        },
        header: t("common.type"),
        enableSorting: !treeMode,
        size: 15000,
      }),
      ...(showTarget
        ? [
            columnHelper.accessor("target", {
              cell: (info) => {
                const { device, group, type } = info.row.original
                if (device) {
                  return (
                    <DeviceBadge>
                      <Link
                        to={`/app/devices/${device.id}/tasks`}
                        onClick={(e) => {
                          e.stopPropagation()
                          removeAllDialogs()
                        }}
                      >
                        {info.getValue()}
                      </Link>
                    </DeviceBadge>
                  )
                }
                if (group && type !== TaskType.PurgeDatabase) {
                  return (
                    <DeviceGroupBadge
                      id={group.id}
                      name={info.getValue() ?? ""}
                      onClick={(e) => {
                        e.stopPropagation()
                        removeAllDialogs()
                      }}
                    />
                  )
                }
                return <Text>{info.getValue()}</Text>
              },
              header: t("common.target"),
              enableSorting: !treeMode,
              size: 15000,
            }),
          ]
        : []),
      ...(showCreator
        ? [
            columnHelper.accessor("creator", {
              cell: (info) => <Text>{info.getValue()}</Text>,
              header: t("common.creator"),
              enableSorting: !treeMode,
              size: 8000,
            }),
          ]
        : []),
      columnHelper.accessor("status", {
        cell: (info) => <TaskStatusBadge status={info.getValue() as TaskStatus} />,
        header: t("common.status"),
        enableSorting: !treeMode,
        size: 8000,
      }),
      columnHelper.accessor("executionDate", {
        cell: (info) => {
          const task = info.row.original
          const repeating = isRepeatingSchedule(task.scheduleType)
          const executionDate = info.getValue()

          const date = (() => {
            switch (task.status) {
              case TaskStatus.New:
              case TaskStatus.Waiting:
              case TaskStatus.Scheduled: {
                const next = computeNextExecutionDate(
                  task.scheduleReference?.getTime() ?? 0,
                  task.scheduleType,
                  task.scheduleFactor ?? 1
                )
                return next ? formatDateTime(next) : t("task.asSoonAsPossible")
              }
              case TaskStatus.Running:
              case TaskStatus.Success:
              case TaskStatus.Failure:
                return executionDate ? formatDateTime(executionDate) : t("common.nA")
              default:
                return t("common.nA")
            }
          })()

          return (
            <Stack direction="row" gap="2" alignItems="center" minW="0">
              <Text truncate flex="1" minW="0">
                {date}
              </Text>
              {repeating && (
                <Tooltip
                  content={`${t("time.every")} ${task.scheduleFactor} ${t(
                    SCHEDULE_UNIT_KEY[task.scheduleType as TaskScheduleType] ?? tKey("time.day", { count: 0 }),
                    { count: task.scheduleFactor ?? 1 }
                  )}`}
                >
                  <Icon size="xs" color="grey.400" flexShrink={0}>
                    <LuRepeat />
                  </Icon>
                </Tooltip>
              )}
            </Stack>
          )
        },
        header: t("time.executionDate"),
        enableSorting: !treeMode,
        size: 16000,
      }),
      ...(showComments
        ? [
            columnHelper.accessor("comments", {
              cell: (info) => <Text truncate>{info.getValue()}</Text>,
              header: t("common.comments"),
              enableSorting: !treeMode,
              size: 25000,
            }),
          ]
        : []),
    ],
    [t, formatDateTime, showTarget, showCreator, showComments, removeAllDialogs, treeMode]
  )

  if (isPending) {
    return (
      <Stack gap="3">
        <Skeleton h="60px" />
        <Skeleton h="60px" />
        <Skeleton h="60px" />
        <Skeleton h="60px" />
      </Stack>
    )
  }

  if (rows.length === 0) {
    return <EmptyResult title={t("task.none")} description={emptyDescription ?? t("task.noMatchingFound")} />
  }

  return (
    <VirtualizedDataTable
      columns={columns}
      data={displayRows}
      primaryKey="id"
      onClickRow={(row) => openTask(row.id)}
      onBottomReached={onBottomReached}
      maxH="540px"
    />
  )
}
