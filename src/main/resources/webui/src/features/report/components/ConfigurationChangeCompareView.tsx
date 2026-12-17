import api from "@/api"
import { ConfigCompareView } from "@/components"
import { useDevice, useDeviceDrivers } from "@/features/device/api"
import { Config } from "@/types"
import { getConfigDeviceAttributeDefinitions } from "@/utils"
import { Center, Spinner, Stack, Text } from "@chakra-ui/react"
import { useQuery } from "@tanstack/react-query"
import { useTranslation } from "react-i18next"
import { QUERIES } from "../constants"

export type ConfigurationChangeCompareViewProps = {
  configId: number
  deviceId: number
}

export default function ConfigurationChangeCompareView(
  props: ConfigurationChangeCompareViewProps
) {
  const { configId, deviceId } = props
  const { t } = useTranslation()

  const { data: drivers, isPending: isDriversLoading } = useDeviceDrivers()
  const { data: device, isPending: isDeviceLoading } = useDevice(deviceId)

  const {
    data: diff,
    isPending: isDiffLoading,
    isError: isDiffError,
  } = useQuery({
    queryKey: [QUERIES.DEVICE_CONFIG_DIFF, configId],
    queryFn: () => api.config.getDiff(configId),
  })

  const isLoading = isDiffLoading || isDriversLoading || isDeviceLoading
  const driver = drivers?.find((t) => t.name === device?.driver?.name)

  const attributeDefinitions = driver
    ? getConfigDeviceAttributeDefinitions(driver.attributes)
    : []

  if (isLoading) {
    return (
      <Center flex="1">
        <Stack gap="3" alignItems="center">
          <Spinner size="lg" />
          <Text>{t("device.config.loadingDevice")}</Text>
        </Stack>
      </Center>
    )
  }

  if (isDiffError || !diff?.original || !diff?.revised) {
    return (
      <Center flex="1">
        <Text color="grey.400">{t("device.config.unableToLoad")}</Text>
      </Center>
    )
  }

  return (
    <ConfigCompareView
      current={diff.original as Config}
      compare={diff.revised as Config}
      attributeDefinitions={attributeDefinitions}
    />
  )
}
