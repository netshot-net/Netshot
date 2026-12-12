import { useDeviceDriverOptions } from "@/features/device/hooks"
import { Box, Stack } from "@chakra-ui/react"
import { useEffect, useMemo } from "react"
import { useForm } from "react-hook-form"
import { useTranslation } from "react-i18next"
import { DeviceDriverSelect } from "@/features/device/components"
import { Select } from "../Select"
import { AttributeForm } from "./AttributeForm"
import { useQueryBuilderAttribute } from "./useQueryBuilderAttribute"

type Props = {
  onInsert(snippet: string): void
}

export function DriverSpecificAttributePanel({ onInsert }: Props) {
  const { t } = useTranslation()
  const driverOptions = useDeviceDriverOptions()
  const queryBuilderAttribute = useQueryBuilderAttribute()

  const form = useForm<{ driver: string | null; attribute: string | null }>({
    defaultValues: { driver: null, attribute: null },
  })
  const [driver, attrName] = form.watch(["driver", "attribute"])

  // Depends only on `driver` and `driverOptions.options` (both stable);
  // `queryBuilderAttribute` itself is a fresh object every render (its factory
  // hook isn't memoized) but `getAllDriverSpecificOption`'s result is otherwise a
  // pure function of those two, so depending on the object would recompute
  // `attributes` every render and, transitively, re-fire the effect below on
  // every render too.
  const attributes = useMemo(
    () => queryBuilderAttribute.getAllDriverSpecificOption(driver),
    // eslint-disable-next-line @eslint-react/exhaustive-deps
    [driver, driverOptions.options]
  )

  useEffect(() => {
    if (driverOptions.options.length > 0 && !form.getValues("driver")) {
      form.setValue("driver", driverOptions.options[0].value?.name ?? null)
    }
  }, [driverOptions.options, form])

  useEffect(() => {
    form.setValue("attribute", attributes[0]?.value.name ?? null)
  }, [attributes, form])

  const attribute = attributes.find((a) => a.value.name === attrName)?.value ?? null

  return (
    <Stack gap="3" pt="3">
      <Stack direction="row" gap="3" alignItems="flex-start">
        <Box flex="1">
          <DeviceDriverSelect control={form.control} name="driver" label={t("device.driver")} />
        </Box>
        {driver && (
          <Box flex="1">
            <Select
              control={form.control}
              name="attribute"
              label={t("common.attribute")}
              options={attributes}
              placeholder={t("common.selectDeviceAttribute")}
              itemToValue={(item) => item.value.name}
            />
          </Box>
        )}
      </Stack>
      {attribute && (
        <AttributeForm key={attribute.name} attribute={attribute} onInsert={onInsert} />
      )}
    </Stack>
  )
}
