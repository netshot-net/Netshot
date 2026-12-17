import type { Schemas } from "@/api/client"
import api from "@/api"
import type { HardwareRuleRequest } from "@/api/hardwareRule"
import { NetshotError } from "@/api/httpClient"
import { MUTATIONS } from "@/constants"
import { useFormDialogWithMutation } from "@/dialog"
import { useToast } from "@/hooks"
import { useLocalization } from "@/i18n"
import { useMutation, useQueryClient } from "@tanstack/react-query"
import { useMemo } from "react"
import { useForm } from "react-hook-form"
import { useTranslation } from "react-i18next"
import React from "react"
import Slot from "@/components/Slot"
import { QUERIES } from "../constants"
import { HardwareRuleFormValues } from "../types"
import HardwareRuleForm from "./HardwareRuleForm"

export type EditHardwareRuleTriggerProps = { rule: Schemas["HardwareRuleBrief"]; children: React.ReactElement<Record<string, unknown>> } & Record<string, unknown>

export default function EditHardwareRuleTrigger({ rule, children, ...rest }: EditHardwareRuleTriggerProps) {
  const { t } = useTranslation()
  const { dayToTimestamp, timestampToDay } = useLocalization()
  const toast = useToast()
  const queryClient = useQueryClient()
  const dialog = useFormDialogWithMutation()

  const defaultValues = useMemo(() => {
    return {
      driver: rule.driver?.name ?? null,
      family: rule?.family ?? "",
      familyRegExp: rule?.familyRegExp ?? false,
      targetGroup: rule.targetGroup?.id ?? null,
      partNumber: rule?.partNumber ?? "",
      partNumberRegExp: rule?.partNumberRegExp ?? false,
      eolDate: rule.eolDate ? dayToTimestamp(rule.eolDate) : undefined,
      eosDate: rule.eosDate ? dayToTimestamp(rule.eosDate) : undefined,
    }
  }, [rule, dayToTimestamp])

  const form = useForm<HardwareRuleFormValues>({
    mode: "onChange",
    defaultValues,
  })

  const mutation = useMutation({
    mutationKey: MUTATIONS.HARDWARE_RULE_UPDATE,
    mutationFn: async (payload: HardwareRuleRequest) =>
      api.hardwareRule.update(rule.id, payload),
    onError(err: NetshotError) {
      toast.error(err)
    },
  })

  const open = () => {
    form.reset(defaultValues)
    const dialogRef = dialog.open(MUTATIONS.HARDWARE_RULE_UPDATE, {
      title: t("compliance.hardware.editRule"),
      description: <HardwareRuleForm rule={rule} />,
      form,
      size: "lg",
      async onSubmit(values: HardwareRuleFormValues) {
        await mutation.mutateAsync({
          driver: values.driver ?? undefined,
          family: values.family,
          familyRegExp: values.familyRegExp,
          targetGroup: values.targetGroup ?? undefined,
          partNumber: values.partNumber,
          partNumberRegExp: values.partNumberRegExp,
          eolDate: values.eolDate ? timestampToDay(values.eolDate) : undefined,
          eosDate: values.eosDate ? timestampToDay(values.eosDate) : undefined,
        })

        dialogRef.close()
        form.reset()

        toast.success({
          title: t("common.success"),
          description: t("compliance.hardware.ruleModified"),
        })

        queryClient.invalidateQueries({ queryKey: [QUERIES.HARDWARE_RULE_LIST] })
      },
      onCancel() {
        form.reset()
      },
      submitButton: {
        label: t("common.applyChanges"),
      },
    })
  }

  return <Slot onTrigger={open} {...rest}>{children}</Slot>
}
