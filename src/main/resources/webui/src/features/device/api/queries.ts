import api from "@/api"
import { Schemas, list, listAll, ListParams, ListResponse } from "@/api/client"
import { NetshotError } from "@/api/httpClient"
import { QUERIES } from "@/constants"
import { Config, Device, DeviceFamily, DeviceTag, DeviceDriver } from "@/types"
import { sortAlphabetical } from "@/utils"
import { useQuery } from "@tanstack/react-query"
import { useCallback } from "react"

export function useDevice(id: number) {
  return useQuery({
    queryKey: [QUERIES.DEVICE_DETAIL, id],
    queryFn: async () => api.device.getById(id),
  })
}

export function useDeviceDrivers() {
  return useQuery({
    queryKey: [QUERIES.DEVICE_DRIVER_LIST],
    queryFn: async () => (await api.device.getAllTypes()) ?? [],
    initialData: [],
  })
}

export function useDeviceDriversWithOptions() {
  return useQuery({
    queryKey: [QUERIES.DEVICE_DRIVER_LIST],
    queryFn: async () => (await api.device.getAllTypes()) ?? [],
    select: useCallback((types: DeviceDriver[]) => {
      return sortAlphabetical(
        types.map((type) => ({
          label: type?.description,
          value: type,
        })),
        "label"
      )
    }, []),
    initialData: [],
  })
}

/** The global credential sets (to pick one for an access of a device). */
export function useCredentialSets() {
  return useQuery({
    queryKey: [QUERIES.CREDENTIAL_SET_LIST, "device-accesses"],
    queryFn: async () => listAll<Schemas["CredentialSetBrief"]>("/credential-sets", { sort: "name" }),
  })
}

/** The Vault instances (to read the secrets of an access from). */
export function useVaultInstanceChoices(enabled = true) {
  return useQuery({
    queryKey: ["vault-instance-choices"],
    enabled,
    queryFn: async () => listAll<Pick<Schemas["VaultInstance"], "id" | "name">>("/vault-instances", {
      fields: "name",
      sort: "name",
      nonAdminUse: true,
    }),
  })
}

export function useDeviceConfigs(deviceId: number | undefined) {
  return useQuery({
    queryKey: [QUERIES.DEVICE_CONFIGS, deviceId],
    queryFn: async () => listAll<Schemas["Config"]>(`/devices/${deviceId}/configs`, { view: "full" }),
    select: (data) => data as Config[],
    enabled: !!deviceId,
  })
}

/** The properties of the devices of the sidebar list (served by the light summary of the devices). */
const DEVICE_ROW_FIELDS = [
  "name",
  "mgmtAddress",
  "status",
  "family",
  "networkClass",
  "driver",
  "softwareLevel",
  "compliant",
  "endOfLife",
  "endOfSale",
] as const satisfies readonly (keyof Device)[]

/** A device of the sidebar list. */
export type DeviceRow = Pick<Device, "id" | (typeof DEVICE_ROW_FIELDS)[number]>

/** The parameters of the list of devices of the sidebar (which devices: the export of the list takes them too). */
export function deviceListParams(groupId: number, query = ""): ListParams {
  return {
    sort: "name",
    group: groupId || undefined,
    query: query || undefined,
  }
}

/** The cache key of the list of devices of the sidebar. */
export function deviceListKey(params: ListParams) {
  return [QUERIES.DEVICE_LIST, params]
}

/**
 * The devices of the sidebar list: all the devices, or those of a group, or those matching a search query
 * (Netshot query language), loaded whole (the list is virtualized). With a query, also gives the query as the server
 * applies it (canonical form), or the error of an invalid query.
 */
export function useDevices(groupId: number, query = "", enabled = true) {
  const params = deviceListParams(groupId, query)
  const result = useQuery<ListResponse<DeviceRow>, NetshotError>({
    queryKey: deviceListKey(params),
    queryFn: async ({ signal }) => 
      list<DeviceRow>("/devices", { ...params, fields: DEVICE_ROW_FIELDS.join(","), cursor: undefined, limit: 0 }, signal),
    enabled,
  })
  return {
    rows: result.data?.results ?? [],
    appliedQuery: result.data?.query ?? undefined,
    error: result.error,
    isPending: result.isPending,
  }
}

export function useDeviceFamilies() {
  return useQuery({
    queryKey: [QUERIES.DEVICE_FAMILY_LIST],
    queryFn: async () => (await api.device.getAllFamilies()) ?? [],
    select: useCallback(
      (data: DeviceFamily[]) =>
        Array.from(new Set(data.map((f) => f.family).filter((f): f is string => Boolean(f)))).sort(),
      []
    ),
  })
}

export function useDevicePartNumbers() {
  return useQuery({
    queryKey: [QUERIES.DEVICE_PART_NUMBER_LIST],
    queryFn: async () => (await api.device.getAllPartNumbers()) ?? [],
    select: useCallback(
      (data: Schemas["PartNumber"][]) =>
        Array.from(new Set(data.map((p) => p.partNumber).filter((p): p is string => Boolean(p)))).sort(),
      []
    ),
  })
}

export function useDeviceSoftwareVersions() {
  return useQuery({
    queryKey: [QUERIES.DEVICE_SOFTWARE_VERSION_LIST],
    queryFn: async () => (await api.device.getAllSoftwareVersions()) ?? [],
    select: useCallback(
      (data: Schemas["SoftwareVersion"][]) =>
        Array.from(new Set(data.map((v) => v.version).filter((v): v is string => Boolean(v)))).sort(),
      []
    ),
  })
}

export function useDeviceTags() {
  return useQuery({
    queryKey: [QUERIES.DEVICE_TAG_LIST],
    queryFn: async () => (await api.device.getAllTags()) ?? [],
    select: useCallback(
      (data: DeviceTag[]) => data.map((tag) => tag.name).filter((n): n is string => Boolean(n)),
      []
    ),
  })
}
