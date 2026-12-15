import { FormControl } from "@/components"
import validators from "@/utils/validators"
import { Stack } from "@chakra-ui/react"
import { useFormContext } from "react-hook-form"
import { useTranslation } from "react-i18next"

export type DomainForm = {
  name: string
  description: string
  server4Address: string
  server6Address: string
}

/** The request of the API for the values of the form (no address: null). */
export function domainPayload(values: DomainForm) {
  return {
    name: values.name,
    description: values.description,
    server4Address: values.server4Address?.trim() || null,
    server6Address: values.server6Address?.trim() || null,
  }
}

export default function DomainForm() {
  const form = useFormContext<DomainForm>()
  const { t } = useTranslation()

  /** The rules of an address: at least one of the two is required (so each one is checked again when the other changes). */
  const addressRules = (
    rule: ReturnType<typeof validators.ipv4>,
    other: "server4Address" | "server6Address"
  ) => ({
    validate: {
      address: rule.validate,
      oneRequired: (value?: string | null) =>
        Boolean(value?.trim() || form.getValues(other)?.trim()) || t("domain.oneAddressRequired"),
    },
    deps: [other],
  })

  return (
    <Stack gap="6">
      <FormControl
        label={t("common.name")}
        placeholder={t("common.eG", { example: t("domain.namePlaceholder") })}
        required
        control={form.control}
        name="name"
      />
      <FormControl
        label={t("common.description")}
        placeholder={t("common.eG", { example: t("domain.descriptionPlaceholder") })}
        required
        control={form.control}
        name="description"
      />
      <FormControl
        label={t("network.serverIpv4Address")}
        placeholder={t("common.eG", { example: "10.4.3.8" })}
        control={form.control}
        name="server4Address"
        rules={addressRules(validators.ipv4(), "server6Address")}
      />
      <FormControl
        label={t("network.serverIpv6Address")}
        placeholder={t("common.eG", { example: "2001:db8::8" })}
        helperText={t("domain.serverAddressHelp")}
        control={form.control}
        name="server6Address"
        rules={addressRules(validators.ipv6(), "server4Address")}
      />
    </Stack>
  )
}
