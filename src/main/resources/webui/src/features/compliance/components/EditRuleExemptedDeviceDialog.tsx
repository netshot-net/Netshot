import { addMonths } from "date-fns"
import api from "@/api"
import { list } from "@/api/client"
import type { Schemas } from "@/api/client"
import type { Exemption, Rule } from "@/api/rule"
import { NetshotError } from "@/api/httpClient"
import { useDebounce, useToast } from "@/hooks"
import { LuArrowLeft, LuArrowRight, LuCalendar, LuSearch } from "react-icons/lu"
import { useDialogConfig } from "@/dialog"
import { DeviceNetworkClass } from "@/types"
import { useLocalization } from "@/i18n"
import { DeviceNetworkClassIcon } from "@/components/entity"
import {
  Box,
  Button,
  Center,
  CloseButton,
  type CollectionItem,
  DatePicker,
  Dialog,
  Field,
  IconButton,
  Input,
  InputGroup,
  Listbox,
  type ListboxRootProps,
  type ListboxValueChangeDetails,
  Portal,
  Stack,
  Text,
  useListCollection,
} from "@chakra-ui/react"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import { useEffect, useRef, useState, type ReactNode, type RefObject } from "react"
import { useTranslation } from "react-i18next"
import { QUERIES } from "../constants"

type ListboxRenderProps<T extends CollectionItem> = {
  contentRef?: RefObject<HTMLDivElement>
  renderItem?: (item: T, itemValue: string, itemLabel: string) => ReactNode
  emptyMessage?: string
} & ListboxRootProps<T>

function ListboxRender<T extends CollectionItem>(props: ListboxRenderProps<T>) {
  const { collection, contentRef, renderItem, emptyMessage, ...rest } = props
  return (
    <Listbox.Root {...rest} collection={collection} selectionMode="multiple">
      <Listbox.Content minH="96" ref={contentRef}>
        {collection.items.length > 0 ? (
          collection.items.map((item) => {
            const itemValue = collection.getItemValue(item)
            const itemLabel = collection.stringifyItem(item) ?? ""
            return (
              <Listbox.Item item={item} key={itemValue} flex="0">
                {renderItem ? (
                  renderItem(item, itemValue ?? "", itemLabel)
                ) : (
                  <Listbox.ItemText>{itemLabel}</Listbox.ItemText>
                )}
                <Listbox.ItemIndicator />
              </Listbox.Item>
            )
          })
        ) : (
          <Center boxSize="full" p="4" color="fg.muted" textStyle="sm">
            {emptyMessage}
          </Center>
        )}
      </Listbox.Content>
    </Listbox.Root>
  )
}

type SearchedDevice = Pick<Schemas["Device"], "id" | "name" | "family" | "status" | "networkClass">

/** An exemption of the dialog, whose device is an exempted one or one found by the search. */
type EditedExemption = Omit<Exemption, "device"> & { device: SearchedDevice }

function DeviceItem({ device }: { device: SearchedDevice }) {
  return (
    <Stack direction="row" gap="2" alignItems="center" opacity={device.status === "DISABLED" ? 0.5 : 1}>
      <DeviceNetworkClassIcon
        networkClass={(device.networkClass ?? "UNKNOWN") as DeviceNetworkClass}
        size="md"
        color="fg.muted"
        flexShrink={0}
      />
      <Stack gap="0">
        <Text fontWeight="medium" textStyle="sm">{device.name}</Text>
        <Text textStyle="xs" color="grey.400">{device.family}</Text>
      </Stack>
    </Stack>
  )
}

export type EditRuleExemptedDeviceDialogProps = {
  policyId: number
  rule: Rule
}

export default function EditRuleExemptedDeviceDialog(props: EditRuleExemptedDeviceDialogProps) {
  const { policyId, rule } = props
  const { t, i18n } = useTranslation()
  const { formatDate, numberToCalendarDate, calendarDateToTimestamp, datePlaceholder } = useLocalization()
  const [now] = useState(() => new Date())
  const toast = useToast()
  const dialogConfig = useDialogConfig()
  const queryClient = useQueryClient()

  const [deviceQuery, setDeviceQuery] = useState("")
  const debouncedQuery = useDebounce(deviceQuery, 200)
  const [leftValues, setLeftValues] = useState<string[]>([])
  const [rightValues, setRightValues] = useState<string[]>([])
  const [exemptedIds, setExemptedIds] = useState<Set<number>>(() => new Set())
  const [newExpirationDate, setNewExpirationDate] = useState<number>(() => addMonths(new Date(), 3).getTime())
  const initializedRef = useRef(false)

  const leftCollection = useListCollection<SearchedDevice>({
    initialItems: [],
    itemToValue: (d) => String(d.id),
    itemToString: (d) => d.name,
  })

  const rightCollection = useListCollection<EditedExemption>({
    initialItems: [],
    itemToValue: (d) => String(d.device?.id),
    itemToString: (d) => d.device.name,
  })

  const { data: exemptedDevices } = useQuery({
    queryKey: [QUERIES.RULE_EXEMPTED_DEVICES, rule?.id],
    queryFn: () => api.rule.getAllExemptedDevices(rule?.id),
  })

  const { data: searchResult } = useQuery({
    queryKey: ["exemption:device:search", debouncedQuery],
    queryFn: () =>
      list<SearchedDevice>("/devices", {
        name__ic: debouncedQuery,
        fields: "name,family,status,networkClass",
        sort: "name",
        limit: 20,
      }),
  })

  useEffect(() => {
    if (!initializedRef.current && exemptedDevices != null) {
      initializedRef.current = true
      rightCollection.set(exemptedDevices)
      setExemptedIds(new Set(exemptedDevices.map((d) => d.device!.id!)))
    }
    // rightCollection is a fresh object every render (useListCollection isn't
    // memoized); adding it here would re-fire this effect on every render its
    // own .set() call causes, looping forever.
    // eslint-disable-next-line @eslint-react/exhaustive-deps
  }, [exemptedDevices])

  useEffect(() => {
    const filtered = (searchResult?.results ?? []).filter((d) => !exemptedIds.has(d.id!))
    leftCollection.set(filtered)
    // leftCollection is a fresh object every render (useListCollection isn't
    // memoized); adding it here would re-fire this effect on every render its
    // own .set() call causes, looping forever.
    // eslint-disable-next-line @eslint-react/exhaustive-deps
  }, [searchResult, exemptedIds])

  const updateMutation = useMutation({
    mutationFn: async (payload: Schemas["ExemptionRequest"][]) =>
      api.rule.updateExemptedDevices(rule.id!, payload),
    onError(err: NetshotError) {
      toast.error(err)
    },
  })

  function transferToRight() {
    const selected = leftCollection.collection.items.filter((item) =>
      leftValues.includes(leftCollection.collection.getItemValue(item) ?? "")
    )
    rightCollection.append(
      ...selected.map((device): EditedExemption => ({ device, expirationDate: new Date(newExpirationDate) }))
    )
    setExemptedIds((prev) => {
      const next = new Set(prev)
      selected.forEach((d) => next.add(d.id!))
      return next
    })
    setLeftValues([])
  }

  function transferToLeft() {
    const removedIds = rightCollection.collection.items
      .filter((item) => rightValues.includes(rightCollection.collection.getItemValue(item) ?? ""))
      .map((d) => d.device!.id!)
    rightCollection.remove(...rightValues)
    setExemptedIds((prev) => {
      const next = new Set(prev)
      removedIds.forEach((id) => next.delete(id))
      return next
    })
    setRightValues([])
  }

  async function applyChanges() {
    const exemptions = rightCollection.collection.items.map((exemption) => ({
      device: exemption.device!.id!,
      expirationDate: exemption.expirationDate!,
    }))

    await updateMutation.mutateAsync(exemptions)

    toast.success({
      title: t("common.success"),
      description: t("policy.rule.exemptedDevicesUpdated", { name: rule.name }),
    })

    queryClient.invalidateQueries({ queryKey: [QUERIES.POLICY_RULE_LIST, policyId] })
    queryClient.invalidateQueries({ queryKey: [QUERIES.RULE_DETAIL, policyId, rule.id] })
    queryClient.invalidateQueries({ queryKey: [QUERIES.RULE_EXEMPTED_DEVICES] })

    dialogConfig.close()
  }

  const dateValue = numberToCalendarDate(newExpirationDate)

  return (
    <Dialog.Root
      open={dialogConfig.props.isOpen}
      placement="center"
      motionPreset="slide-in-bottom"
      size="xl"
      variant={dialogConfig.props.variant}
      closeOnInteractOutside={false}
      closeOnEscape={false}
      scrollBehavior="inside"
      onOpenChange={(e) => {
        if (!e.open) dialogConfig.close()
      }}
      onExitComplete={() => {
        if (dialogConfig.props?.onCancel) dialogConfig.props.onCancel()
        dialogConfig.remove()
      }}
    >
      <Portal>
        <Dialog.Backdrop />
        <Dialog.Positioner>
          <Dialog.Content>
            <Dialog.Header as="h3" fontSize="2xl" fontWeight="semibold">
              {t("policy.rule.exemptedDevices")}
              <Dialog.CloseTrigger />
            </Dialog.Header>
            <Dialog.Body pb="7">
              <Stack direction="row" gap="4" alignItems="stretch">
                {/* Left column: search + device pool */}
                <Stack flex="1" minW="0" gap="2">
                  <InputGroup startElement={<LuSearch />}>
                    <Input
                      placeholder={t("policy.rule.searchDeviceToExempt")}
                      value={deviceQuery}
                      onChange={(e) => setDeviceQuery(e.target.value)}
                    />
                  </InputGroup>
                  <Box borderWidth="1px" borderColor="grey.100" borderRadius="xl" overflow="hidden">
                    <ListboxRender
                      collection={leftCollection.collection}
                      value={leftValues}
                      onValueChange={(e: ListboxValueChangeDetails) => setLeftValues(e.value)}
                      emptyMessage={deviceQuery ? t("device.noDeviceFound") : t("device.startTypingToFind")}
                      renderItem={(device) => (
                        <Listbox.ItemText>
                          <DeviceItem device={device} />
                        </Listbox.ItemText>
                      )}
                    />
                  </Box>
                  <Text textStyle="xs" color="fg.muted" px="3">{t("device.searchLimitNotice", { count: 20 })}</Text>
                </Stack>

                {/* Transfer buttons + date */}
                <Stack gap="2" alignItems="center" justifyContent="center">
                  <Field.Root>
                    <Stack gap="1" alignItems="flex-start">
                      <Field.Label>
                        {t("time.endDate")}
                      </Field.Label>
                      <DatePicker.Root
                        value={dateValue ? [dateValue] : []}
                        onValueChange={({ value }) => {
                          if (value.length > 0) setNewExpirationDate(calendarDateToTimestamp(value[0]))
                        }}
                        locale={i18n.language}
                        closeOnSelect
                      >
                        <DatePicker.Control w="44">
                          <DatePicker.Input placeholder={datePlaceholder} />
                          <DatePicker.IndicatorGroup>
                            <DatePicker.Trigger asChild>
                              <IconButton size="xs" variant="ghost" borderRadius="xl" aria-label={t("common.openCalendar")}>
                                <LuCalendar />
                              </IconButton>
                            </DatePicker.Trigger>
                          </DatePicker.IndicatorGroup>
                        </DatePicker.Control>
                        <Portal>
                          <DatePicker.Positioner>
                            <DatePicker.Content>
                              <DatePicker.View view="day">
                                <DatePicker.Header />
                                <DatePicker.DayTable />
                              </DatePicker.View>
                              <DatePicker.View view="month">
                                <DatePicker.Header />
                                <DatePicker.MonthTable />
                              </DatePicker.View>
                              <DatePicker.View view="year">
                                <DatePicker.Header />
                                <DatePicker.YearTable />
                              </DatePicker.View>
                            </DatePicker.Content>
                          </DatePicker.Positioner>
                        </Portal>
                      </DatePicker.Root>
                    </Stack>
                  </Field.Root>
                  <IconButton
                    variant="outline"
                    aria-label={t("common.add")}
                    disabled={leftValues.length === 0}
                    onClick={transferToRight}
                  >
                    <LuArrowRight />
                  </IconButton>
                  <IconButton
                    variant="outline"
                    aria-label={t("common.remove")}
                    disabled={rightValues.length === 0}
                    onClick={transferToLeft}
                  >
                    <LuArrowLeft />
                  </IconButton>
                </Stack>

                {/* Right column: exempted devices */}
                <Stack flex="1" minW="0" gap="2">
                  <Field.Root>
                    <Field.Label>{t("policy.rule.currentExemptions")}</Field.Label>
                  </Field.Root>
                  <Box borderWidth="1px" borderColor="grey.100" borderRadius="xl" overflow="hidden">
                    <ListboxRender
                      collection={rightCollection.collection}
                      value={rightValues}
                      onValueChange={(e: ListboxValueChangeDetails) => setRightValues(e.value)}
                      emptyMessage={t("policy.rule.noExemptedDeviceSelected")}
                      renderItem={(device, _, itemLabel) => (
                        <Listbox.ItemText>
                          <Stack direction="row" gap="2" alignItems="center">
                            <DeviceNetworkClassIcon
                              networkClass={(device.device?.networkClass ?? "UNKNOWN") as DeviceNetworkClass}
                              size="md"
                              color="fg.muted"
                              flexShrink={0}
                            />
                            <Stack gap="0">
                              <Text fontWeight="medium" textStyle="sm">{itemLabel}</Text>
                              <Text textStyle="xs" color={device.expirationDate && device.expirationDate < now ? "fg.error" : "fg.muted"}>
                                {t("time.expiresOn", { date: device.expirationDate ? formatDate(device.expirationDate) : "" })}
                              </Text>
                            </Stack>
                          </Stack>
                        </Listbox.ItemText>
                      )}
                    />
                  </Box>
                </Stack>
              </Stack>
            </Dialog.Body>
            <Dialog.Footer>
              <Stack direction="row" gap="3">
                <Button variant="default" onClick={() => dialogConfig.close()}>
                  {t("common.cancel")}
                </Button>
                <Button variant="primary" loading={updateMutation.isPending} onClick={applyChanges}>
                  {t("common.applyChanges")}
                </Button>
              </Stack>
            </Dialog.Footer>
            <Dialog.CloseTrigger asChild>
              <CloseButton size="sm" variant="outline" />
            </Dialog.CloseTrigger>
          </Dialog.Content>
        </Dialog.Positioner>
      </Portal>
    </Dialog.Root>
  )
}
