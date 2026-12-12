import { createOptionHook } from "@/hooks"
import { tKey } from "@/i18n/tKey"
import { ExportMimeType } from "../types"

export const useExportMimesTypesOptions = createOptionHook([
  {
    label: tKey("report.exportFormatXlsx"),
    description: tKey("report.exportFormatXlsxDescription"),
    value: ExportMimeType.Xlsx,
  },
  {
    label: tKey("report.exportFormatCsv"),
    description: tKey("report.exportFormatCsvDescription"),
    value: ExportMimeType.Csv,
  },
])
