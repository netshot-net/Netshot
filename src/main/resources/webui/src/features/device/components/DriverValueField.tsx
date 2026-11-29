import FormControl from "@/components/FormControl"
import { Select } from "@/components/Select"
import Switch from "@/components/Switch"
import { DriverOptionType } from "@/types"
import { Control, FieldPath, FieldValues } from "react-hook-form"

export type DriverValueFieldDefinition = {
  type: DriverOptionType
  label: string
  description?: string
  choices?: string[]
}

export type DriverValueFieldProps<T extends FieldValues> = {
  control: Control<T>
  name: FieldPath<T>
  definition: DriverValueFieldDefinition
  /** A value is needed (not applicable to a boolean: a switch always has a value). */
  required?: boolean
}

/**
 * Renders a single driver-declared, user-provided field (a script `Input`
 * parameter or a per-device `Options` entry - both share the same
 * text/boolean type vocabulary), dispatching to the matching existing
 * widget rather than introducing new ones. A non-empty `choices` list
 * renders as a select regardless of type; only the value's type changes.
 */
export default function DriverValueField<T extends FieldValues>(props: DriverValueFieldProps<T>) {
  const { control, name, definition, required = false } = props

  if (definition.type === DriverOptionType.Boolean) {
    return <Switch control={control} name={name} label={definition.label} description={definition.description} />
  }

  if (definition.choices && definition.choices.length > 0) {
    const options = definition.choices.map((choice) => ({ label: choice, value: choice }))
    return (
      <Select
        control={control}
        name={name}
        label={definition.label}
        helperText={definition.description}
        required={required}
        options={options}
        itemToString={(item) => item.label}
        itemToValue={(item) => item.value}
      />
    )
  }

  return (
    <FormControl
      control={control}
      name={name}
      label={definition.label}
      placeholder={definition.description}
      required={required}
    />
  )
}
