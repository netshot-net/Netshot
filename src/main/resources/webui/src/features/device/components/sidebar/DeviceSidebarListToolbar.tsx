import { Tooltip } from "@/components/ui/tooltip"
import { QUERIES } from "@/constants"
import { ExportDataTrigger } from "@/features/report/components"
import { ButtonGroup, IconButton, Spacer, Stack, Text } from "@chakra-ui/react"
import { useQueryClient } from "@tanstack/react-query"
import { useCallback, useMemo, useState } from "react"
import { useTranslation } from "react-i18next"
import { LuDownload, LuListChecks, LuRefreshCcw } from "react-icons/lu"
import { useMatch } from "react-router"
import { useShallow } from "zustand/react/shallow"
import { useDeviceSidebarStore } from "../../stores"

export default function DeviceSidebarListToolbar() {
  const { t } = useTranslation()
  const queryClient = useQueryClient()
  const { isSelectedAll, total, selected, selectAll, listParams } = useDeviceSidebarStore(
    useShallow((state) => ({
      isSelectedAll: state.isSelectedAll,
      total: state.total,
      selected: state.selected,
      selectAll: state.selectAll,
      listParams: state.listParams,
    }))
  )
  // Without a selection in the store (e.g. after a page reload), the device of the URL is the selected one
  const currentDeviceId = Number(useMatch("/app/devices/:id/*")?.params.id) || null
  const selectedIds = useMemo(
    () =>
      selected.length > 0
        ? selected.map((device) => device.id)
        : currentDeviceId
          ? [currentDeviceId]
          : [],
    [selected, currentDeviceId]
  )
  // The list keeps showing its rows while it is fetched again: the button tells the refresh is in progress
  const [isRefreshing, setIsRefreshing] = useState(false)
  const onRefresh = useCallback(async () => {
    setIsRefreshing(true)
    try {
      await queryClient.invalidateQueries({ queryKey: [QUERIES.DEVICE_LIST] })
    } finally {
      setIsRefreshing(false)
    }
  }, [queryClient])

  return (
    <Stack direction="row" alignItems="center" px="6" py="3">
      <Text>{t("device.device", { count: total })}</Text>
      <Spacer />
      <ButtonGroup attached size="sm" variant="outline">
        <Tooltip content={t("common.selectAll")}>
          <IconButton
            aria-label={t("common.selectAll")}
            disabled={total === 0 || isSelectedAll()}
            onClick={() => selectAll()}
          >
            <LuListChecks />
          </IconButton>
        </Tooltip>
        <Tooltip content={t("device.exportList")}>
          <ExportDataTrigger deviceList={{ params: listParams ?? {}, total, selectedIds }}>
            <IconButton aria-label={t("device.exportList")} disabled={total === 0 || !listParams}>
              <LuDownload />
            </IconButton>
          </ExportDataTrigger>
        </Tooltip>
        <Tooltip content={t("device.refreshList")}>
          <IconButton
            aria-label={t("device.refreshList")}
            loading={isRefreshing}
            onClick={onRefresh}
          >
            <LuRefreshCcw />
          </IconButton>
        </Tooltip>
      </ButtonGroup>
    </Stack>
  )
}
