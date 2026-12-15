import { FormControl } from "@/components"
import { LuCopy, LuRefreshCcw } from "react-icons/lu"
import { FormControlType } from "@/components/FormControl"
import { Select } from "@/components/Select"
import { Tooltip } from "@/components/ui/tooltip"
import { useToast, useUserLevelOptions } from "@/hooks"
import { generateToken } from "@/utils"
import { Alert, IconButton, Stack } from "@chakra-ui/react"
import { addDays } from "date-fns"
import { useCallback, useMemo } from "react"
import { useFormContext, useWatch } from "react-hook-form"
import { useTranslation } from "react-i18next"

/** When a new token expires: after a number of days, on a chosen date, or never. */
export type ApiTokenExpiration = "30" | "90" | "365" | "custom" | "never"

export type ApiTokenForm = {
  description: string
  level: string
  token: string
  expiration: ApiTokenExpiration
  /** The chosen expiration date (timestamp), with the custom expiration. */
  expirationDate: number | null
}

/** Gives the expiration date of a new token (undefined: it never expires). */
export function expirationDateOf(values: ApiTokenForm) {
  switch (values.expiration) {
    case "never":
      return undefined
    case "custom":
      return new Date(values.expirationDate!)
    default:
      return addDays(new Date(), +values.expiration)
  }
}

export default function ApiTokenForm() {
  const form = useFormContext<ApiTokenForm>()
  const { t } = useTranslation()
  const toast = useToast()
  const userLevelOptions = useUserLevelOptions()

  const expiration = useWatch({ control: form.control, name: "expiration" })
  const expirationOptions = useMemo(
    () => [
      { label: t("api.expiration.inDays", { count: 30 }), value: "30" },
      { label: t("api.expiration.inDays", { count: 90 }), value: "90" },
      { label: t("api.expiration.inOneYear"), value: "365" },
      { label: t("api.expiration.customDate"), value: "custom" },
      { label: t("api.expiration.never"), value: "never" },
    ],
    [t]
  )

  const generate = useCallback(() => {
    form.setValue("token", generateToken())
  }, [form])

  const copy = useCallback(() => {
    const values = form.getValues()

    navigator.clipboard.writeText(values.token)

    toast.info({
      title: t("api.tokenCopied"),
      description: t("api.pleaseSaveSecurely"),
    })
  }, [form, toast, t])

  return (
    <Stack gap="6">
      <Stack direction="row" gap="5" alignItems="flex-end">
        <FormControl
          label={t("common.token")}
          control={form.control}
          name="token"
          fontFamily="mono"
          required
          suffix={
            <Tooltip content={t("common.copy")}>
              <IconButton
                aria-label={t("api.copyToken")}
                onClick={copy}
                variant="ghost"
                size="xs"
              >
                <LuCopy />
              </IconButton>
            </Tooltip>
          }
        />
        <IconButton aria-label={t("api.refreshToken")} onClick={generate}>
          <LuRefreshCcw />
        </IconButton>
      </Stack>
      <Alert.Root variant="warning">
        <Alert.Indicator />
        <Alert.Title>
          {t("api.pleaseCopyToken")}
        </Alert.Title>
      </Alert.Root>
      <FormControl
        label={t("common.description")}
        placeholder={t("common.eG", { example: t("api.descriptionPlaceholder") })}
        required
        control={form.control}
        name="description"
      />
      <Select
        required
        options={userLevelOptions.options}
        control={form.control}
        name="level"
        label={t("user.permissionLevel")}
      />
      <Select
        required
        options={expirationOptions}
        control={form.control}
        name="expiration"
        label={t("api.expiration.label")}
      />
      {expiration === "custom" && (
        <FormControl
          required
          control={form.control}
          name="expirationDate"
          label={t("api.expiration.date")}
          type={FormControlType.Date}
          rules={{
            validate: (value) => (!!value && +value > Date.now()) || t("api.expiration.mustBeFuture"),
          }}
        />
      )}
    </Stack>
  )
}
