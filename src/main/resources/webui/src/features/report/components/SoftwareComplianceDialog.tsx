import { Schemas } from "@/api/client"
import { useListAll } from "@/hooks/useListAll"
import { EmptyResult, VirtualizedDataTable } from "@/components"
import { useDialogConfig } from "@/dialog"
import { DEVICE_SOFTWARE_LEVEL_CONFIG, DeviceBadge, DeviceGroupBadge, DeviceSoftwareLevelBadge } from "@/components/entity"
import { DeviceNetworkClass, DeviceSoftwareLevel } from "@/types"
import { CloseButton, Dialog, Heading, Portal, Skeleton, Stack, Text } from "@chakra-ui/react"
import { createColumnHelper } from "@tanstack/react-table"
import { useMemo } from "react"
import { useTranslation } from "react-i18next"
import { Link, useNavigate } from "react-router"
import { QUERIES } from "../constants"

/** The properties of the devices the table shows. */
type DeviceRow = Pick<Schemas["Device"], "id" | "name" | "networkClass" | "family" | "softwareVersion">

export type SoftwareComplianceDialogProps = {
  groupId: number
  groupName: string
  level: DeviceSoftwareLevel
}

const columnHelper = createColumnHelper<DeviceRow>()

export default function SoftwareComplianceDialog(props: SoftwareComplianceDialogProps) {
  const { groupId, groupName, level } = props
  const { t } = useTranslation()
  const dialogConfig = useDialogConfig()
  const navigate = useNavigate()

  const { rows: data, isPending } = useListAll<DeviceRow>(
    [QUERIES.SOFTWARE_COMPLIANCE_DEVICES, groupId, level],
    "/devices",
    {
      group: groupId,
      // The "non compliant" devices are those the software rules give no level to
      softwareLevel: level === DeviceSoftwareLevel.GOLD || level === DeviceSoftwareLevel.SILVER || level === DeviceSoftwareLevel.BRONZE ? level : "UNKNOWN",
      fields: "name,networkClass,family,softwareVersion",
      sort: "name",
    }
  )

  function goToDevice(device: DeviceRow) {
    dialogConfig.close()
    navigate(`/app/devices/${device.id}/compliance?open=software&group=${groupId}`)
  }

  const columns = useMemo(
    () => [
      columnHelper.accessor("name", {
        cell: (info) => (
          <DeviceBadge networkClass={info.row.original.networkClass as DeviceNetworkClass | undefined}>
            <Link
              to={`/app/devices/${info.row.original.id}/compliance?open=software&group=${groupId}`}
              onClick={(evt) => {
                evt.stopPropagation()
                dialogConfig.close()
              }}
            >
              {info.getValue()}
            </Link>
          </DeviceBadge>
        ),
        header: t("device.label"),
      }),
      columnHelper.accessor("family", {
        cell: (info) => <Text>{info.getValue()}</Text>,
        header: t("common.family"),
      }),
      columnHelper.accessor("softwareVersion", {
        cell: (info) => <Text>{info.getValue()}</Text>,
        header: t("compliance.software.version"),
      }),
    ],
    // eslint-disable-next-line @eslint-react/exhaustive-deps
    [t]
  )

  return (
    <Dialog.Root
      scrollBehavior="inside"
      size="xl"
      open={dialogConfig.props.isOpen}
      closeOnEscape={false}
      closeOnInteractOutside={false}
      onOpenChange={(e) => {
        if (!e.open) {
          dialogConfig.close()
        }
      }}
      onExitComplete={() => {
        dialogConfig.remove()
      }}
    >
      <Portal>
        <Dialog.Backdrop />
        <Dialog.Positioner>
          <Dialog.Content height="80vh">
            <Dialog.Header display="flex" alignItems="center" gap="4">
              <Heading as="h3" fontSize="2xl" fontWeight="semibold">
                {t("compliance.software.versionLabel")}
              </Heading>
              <DeviceGroupBadge id={groupId} name={groupName} onClick={() => dialogConfig.close()} />
              <DeviceSoftwareLevelBadge level={level} />
            </Dialog.Header>
            <Dialog.Body overflowY="auto" display="flex" flexDirection="column" flex="1" pb="7">
              {isPending ? (
                <Stack gap="3">
                  <Skeleton h="60px" />
                  <Skeleton h="60px" />
                  <Skeleton h="60px" />
                  <Skeleton h="60px" />
                </Stack>
              ) : (
                <>
                  {data.length > 0 ? (
                    <VirtualizedDataTable
                      data={data}
                      columns={columns}
                      onClickRow={goToDevice}
                      primaryKey="id"
                      flex="1"
                      minH="0"
                    />
                  ) : (
                    <EmptyResult
                      title={t("device.none")}
                      description={t("device.withLevelAppearsWhenSoftwareRuleValidated", {
                        level: t(DEVICE_SOFTWARE_LEVEL_CONFIG[level].labelKey),
                      })}
                    />
                  )}
                </>
              )}
            </Dialog.Body>
            <Dialog.CloseTrigger asChild>
              <CloseButton size="sm" variant="outline" />
            </Dialog.CloseTrigger>
          </Dialog.Content>
        </Dialog.Positioner>
      </Portal>
    </Dialog.Root>
  )
}
