import api from "@/api"
import { ListParams } from "@/api/client"
import { ExportInclude } from "@/api/report"
import { NetshotError } from "@/api/httpClient"
import { Switch } from "@/components"
import { DomainSelect } from "@/features/administration/components"
import { TreeGroupSelector } from "@/features/group"
import { MUTATIONS } from "@/constants"
import { useFormDialogWithMutation } from "@/dialog"
import { useToast } from "@/hooks"
import { TranslationKey } from "@/i18n/tKey"
import { download } from "@/utils"
import { Field, Icon, RadioCard, Stack, Text } from "@chakra-ui/react"
import { useMutation } from "@tanstack/react-query"
import { useEffect } from "react"
import { Controller, FieldPath, useForm, useFormContext, useWatch } from "react-hook-form"
import { useTranslation } from "react-i18next"
import React from "react"
import { LuFileSpreadsheet, LuFileText } from "react-icons/lu"
import Slot from "@/components/Slot"
import { useExportMimesTypesOptions } from "../hooks"
import { ExportMimeType } from "../types"

/** The maximum number of selected devices which can be exported by ID (each ID is a parameter of the request URL). */
export const MAX_EXPORTED_SELECTED_DEVICES = 500

/**
 * The devices of the device list, when the export is started from it: the export is then about the devices of the
 * list (its filters) or about the selected devices, instead of a domain and groups.
 */
export type ExportDeviceList = {
  /** The parameters of the list (search query, group, sort). */
  params: ListParams
  /** The number of devices of the list. */
  total: number
  /** The IDs of the selected devices. */
  selectedIds: number[]
}

/** The icons of the export formats. */
const FORMAT_ICONS = {
  [ExportMimeType.Xlsx]: LuFileSpreadsheet,
  [ExportMimeType.Csv]: LuFileText,
}

type Form = {
  onlySelected: boolean
  format: ExportMimeType
  domain: string
  groups: number[]
  withGroups: boolean
  withInterfaces: boolean
  withInventory: boolean
  withInventoryHistory: boolean
  withCompliance: boolean
  withDeviceDriverAttributes: boolean
}

type SheetSwitch = {
  name: FieldPath<Form>
  label: TranslationKey
  description: TranslationKey
}

/** Whether the selected devices can be exported alone (some, not all, and not too many of them). */
function canExportSelected(deviceList: ExportDeviceList) {
  const count = deviceList.selectedIds.length
  return count > 0 && count < deviceList.total
}

/** The choice of the devices of the list: all of them, or only the selected ones (when some, not all, are selected). */
function DeviceListScope({ deviceList }: { deviceList: ExportDeviceList }) {
  const { t } = useTranslation()
  const form = useFormContext<Form>()
  const selectedCount = deviceList.selectedIds.length
  const tooMany = selectedCount > MAX_EXPORTED_SELECTED_DEVICES

  if (!canExportSelected(deviceList)) {
    return null
  }

  return (
    <Stack direction="row" gap="6" alignItems="start">
      <Stack gap="0" flex="1">
        <Text fontWeight="medium">{t("report.exportScopeSelected", { count: selectedCount })}</Text>
        <Text color="grey.400">
          {tooMany
            ? t("report.exportScopeSelectedTooMany", { max: MAX_EXPORTED_SELECTED_DEVICES })
            : t("report.exportScopeSelectedDescription")}
        </Text>
      </Stack>
      <Switch w="initial" control={form.control} name="onlySelected" disabled={tooMany} />
    </Stack>
  )
}

/** The title of the dialog started from the device list: the number of devices to export. */
function DeviceListExportTitle({ deviceList }: { deviceList: ExportDeviceList }) {
  const { t } = useTranslation()
  const form = useFormContext<Form>()
  const onlySelected = useWatch({ control: form.control, name: "onlySelected" })
  const count =
    onlySelected && canExportSelected(deviceList) ? deviceList.selectedIds.length : deviceList.total
  return <>{t("report.exportDevicesTitle", { count })}</>
}

function FormatSelector() {
  const { t } = useTranslation()
  const form = useFormContext<Form>()
  const exportMimesTypesOptions = useExportMimesTypesOptions()

  return (
    <Field.Root required>
      <Field.Label>
        {t("common.outputFormat")}
        <Field.RequiredIndicator />
      </Field.Label>
      <Controller
        control={form.control}
        name="format"
        render={({ field }) => (
          <RadioCard.Root
            value={field.value}
            onValueChange={({ value }) => field.onChange(value)}
            orientation="horizontal"
            size="sm"
            width="full"
            display="flex"
            flexDirection="row"
            gap="3"
          >
            {exportMimesTypesOptions.options.map((option) => (
              <RadioCard.Item key={option.value} value={option.value} flex="1">
                <RadioCard.ItemHiddenInput />
                <RadioCard.ItemControl>
                  <RadioCard.ItemContent>
                    <Icon size="xl" mb="2">
                      {React.createElement(FORMAT_ICONS[option.value])}
                    </Icon>
                    <RadioCard.ItemText>{option.label}</RadioCard.ItemText>
                    <RadioCard.ItemDescription>{option.description}</RadioCard.ItemDescription>
                  </RadioCard.ItemContent>
                  <RadioCard.ItemIndicator />
                </RadioCard.ItemControl>
              </RadioCard.Item>
            ))}
          </RadioCard.Root>
        )}
      />
    </Field.Root>
  )
}

function ExportDataForm({ deviceList }: { deviceList?: ExportDeviceList }) {
  const { t } = useTranslation()
  const form = useFormContext<Form>()

  const [withInventory, format] = useWatch({
    control: form.control,
    name: ["withInventory", "format"],
  })

  useEffect(() => {
    if (!withInventory) {
      form.setValue("withInventoryHistory", false)
    }
  }, [form, withInventory])

  const sheets: SheetSwitch[] = [
    { name: "withGroups", label: "group.details", description: "group.exportInfo" },
    {
      name: "withDeviceDriverAttributes",
      label: "device.driverSpecificAttributes",
      description: "report.exportDriverAttributes",
    },
    {
      name: "withInterfaces",
      label: "device.interface.list",
      description: "device.interface.export",
    },
    { name: "withInventory", label: "common.inventory", description: "device.module.export" },
    {
      name: "withInventoryHistory",
      label: "device.module.history",
      description: "device.module.exportHistory",
    },
    {
      name: "withCompliance",
      label: "compliance.information",
      description: "report.exportCompliance",
    },
  ]

  return (
    <Stack gap="6">
      {deviceList ? (
        <DeviceListScope deviceList={deviceList} />
      ) : (
        <>
          <DomainSelect control={form.control} name="domain" withAny />
          <TreeGroupSelector control={form.control} name="groups" isMulti withAny />
        </>
      )}
      <FormatSelector />
      {format === ExportMimeType.Xlsx && (
        <Stack gap="4">
          <Text fontWeight="semibold">{t("report.exportSheets")}</Text>
          {sheets.map((sheet) => (
            <Stack key={sheet.name} direction="row" gap="6" alignItems="start">
              <Stack gap="0" flex="1">
                <Text fontWeight="medium">{t(sheet.label)}</Text>
                <Text color="grey.400">{t(sheet.description)}</Text>
              </Stack>
              <Switch
                w="initial"
                control={form.control}
                name={sheet.name}
                disabled={sheet.name === "withInventoryHistory" && !withInventory}
              />
            </Stack>
          ))}
        </Stack>
      )}
    </Stack>
  )
}

export type ExportDataTriggerProps = {
  children: React.ReactElement<Record<string, unknown>>
  /** The device list the export is started from; without it, the export is about a domain and groups (reports). */
  deviceList?: ExportDeviceList
} & Record<string, unknown>

/** Opens the dialog of the export of the devices (from the reports, or from the device list). */
export default function ExportDataTrigger({
  children,
  deviceList,
  ...rest
}: ExportDataTriggerProps) {
  const { t } = useTranslation()
  const toast = useToast()
  const exportMimesTypesOptions = useExportMimesTypesOptions()
  const dialog = useFormDialogWithMutation()

  const form = useForm<Form>({
    mode: "onChange",
    defaultValues: {
      onlySelected: false,
      format: exportMimesTypesOptions.getFirst().value,
      domain: "",
      groups: [],
      withGroups: false,
      withInterfaces: false,
      withInventory: false,
      withInventoryHistory: false,
      withCompliance: false,
      withDeviceDriverAttributes: false,
    },
  })

  const mutation = useMutation({
    mutationKey: MUTATIONS.EXPORT_DATA,
    mutationFn: async (params: {
      params: ListParams
      format: ExportMimeType
      include: ExportInclude[]
    }) => api.report.exportDevices(params.params, params.format, params.include),
    onError(err: NetshotError) {
      toast.error(err)
    },
  })

  /** The devices to export: the filters of the list, the selected devices, or the domain and groups. */
  function deviceParams(values: Form): ListParams {
    if (deviceList) {
      if (
        values.onlySelected &&
        canExportSelected(deviceList) &&
        deviceList.selectedIds.length <= MAX_EXPORTED_SELECTED_DEVICES
      ) {
        return { id: deviceList.selectedIds, sort: deviceList.params.sort }
      }
      return deviceList.params
    }
    return {
      sort: "name",
      mgmtDomain: values.domain ? [+values.domain] : undefined,
      group: values.groups?.length ? values.groups : undefined,
    }
  }

  const open = () => {
    // From the device list, only the selected devices by default, if they can be exported alone
    const onlySelected = Boolean(
      deviceList &&
      canExportSelected(deviceList) &&
      deviceList.selectedIds.length <= MAX_EXPORTED_SELECTED_DEVICES
    )
    form.reset({ ...form.getValues(), onlySelected })
    dialog.open(MUTATIONS.EXPORT_DATA, {
      title: deviceList ? (
        <DeviceListExportTitle deviceList={deviceList} />
      ) : (
        t("common.exportData")
      ),
      description: <ExportDataForm deviceList={deviceList} />,
      form,
      size: "lg",
      async onSubmit(values: Form) {
        const include: ExportInclude[] = []
        if (values.format === ExportMimeType.Xlsx) {
          if (values.withGroups) include.push("groups")
          if (values.withInterfaces) include.push("interfaces")
          if (values.withInventory) include.push("inventory")
          if (values.withInventoryHistory) include.push("inventoryHistory")
          if (values.withCompliance) include.push("compliance")
          if (values.withDeviceDriverAttributes) include.push("driverAttributes")
        }
        const res = await mutation.mutateAsync({
          params: deviceParams(values),
          format: values.format,
          include,
        })

        download(res.blob, res.fileName)
        toast.success({
          title: t("common.success"),
          description: t("report.exportSuccess"),
        })
      },
      onCancel() {
        form.reset()
      },
      submitButton: {
        label: t("common.download"),
      },
      cancelButton: {
        label: t("common.close"),
      },
    })
  }

  return (
    <Slot onTrigger={open} {...rest}>
      {children}
    </Slot>
  )
}
