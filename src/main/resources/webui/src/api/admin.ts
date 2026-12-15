import { Schemas, client, list, listAll, replace } from "./client"

export type ApiToken = Schemas["ApiToken"]
export type ApiTokenCreated = Schemas["ApiTokenCreated"]
export type ApiTokenRequest = Schemas["ApiTokenRequest"]
export type ClusterMember = Schemas["ClusterMember"]
export type CredentialSet = Schemas["CredentialSet"]
export type CredentialSetRequest = Schemas["CredentialSetRequest"]
export type DeviceDriver = Schemas["DeviceDriver"]
export type Domain = Schemas["Domain"]
export type User = Schemas["User"]
export type UserRequest = Schemas["UserRequest"]
export type VaultConnectionTest = Schemas["VaultConnectionTest"]
export type VaultInstance = Schemas["VaultInstance"]
export type VaultInstanceRequest = Schemas["VaultInstanceRequest"]

// The generated types of the hooks are not usable as they are (the hook type is polymorphic): the web hook, the
// only kind of hook for now, is described here.
export type HookTrigger = Schemas["HookTrigger"]

export type Hook = {
  id?: number
  url?: string
  display?: string
  type: "WEB"
  name: string
  enabled: boolean
  triggers: HookTrigger[]
  action: "POST_JSON" | "POST_XML" | "POST_YAML"
  targetUrl: string
  httpsCaTrustMode: "TRUST_ANY" | "SYSTEM_TRUSTSTORE" | "CUSTOM_CA"
  httpsCustomCaCertificate?: string | null
}

export type HookRequest = Omit<Hook, "id" | "url" | "display">

/** The ETag (If-Match) of a versioned object. */
export function etagOf(object: { revision?: number } | null | undefined) {
  return object?.revision === undefined || object.revision === null ? null : `"${object.revision}"`
}

function ifMatch(revision?: number | null) {
  return revision === undefined || revision === null ? undefined : { "If-Match": `"${revision}"` }
}

async function createApiToken(payload: ApiTokenRequest) {
  return (await client.post<ApiTokenCreated, ApiTokenRequest>("/api-tokens", payload)) as ApiTokenCreated
}

async function removeApiToken(id: number) {
  return client.delete(`/api-tokens/${id}`)
}

/** All the global credential sets (the choices of the devices' accesses). */
async function fetchAllCredentialSets() {
  return listAll<Schemas["CredentialSetBrief"]>("/credential-sets", { sort: "name" })
}

/** A credential set in its full view (to edit it). */
async function getCredentialSet(id: number) {
  return (await client.get<CredentialSet>(`/credential-sets/${id}`)) as CredentialSet
}

async function createCredentialSet(payload: CredentialSetRequest) {
  return (await client.post<CredentialSet, CredentialSetRequest>("/credential-sets", payload)) as CredentialSet
}

async function updateCredentialSet(id: number, payload: CredentialSetRequest, revision?: number | null) {
  return replace<CredentialSet, CredentialSetRequest>(`/credential-sets/${id}`, payload, etagOf({ revision: revision ?? undefined }))
}

async function removeCredentialSet(id: number, revision?: number | null) {
  return client.delete(`/credential-sets/${id}`, { headers: ifMatch(revision) })
}

/** All the domains (the choices of the domain selectors). */
async function fetchAllDomains() {
  return listAll<Schemas["DomainBrief"]>("/domains", { sort: "name" })
}

/** A domain in its full view (to edit it). */
async function getDomain(id: number) {
  return (await client.get<Domain>(`/domains/${id}`)) as Domain
}

async function createDomain(payload: Partial<Domain>) {
  return (await client.post<Domain, Partial<Domain>>("/domains", payload)) as Domain
}

async function updateDomain(id: number, payload: Partial<Domain>, revision?: number | null) {
  return replace<Domain, Partial<Domain>>(`/domains/${id}`, payload, etagOf({ revision: revision ?? undefined }))
}

async function removeDomain(id: number, revision?: number | null) {
  return client.delete(`/domains/${id}`, { headers: ifMatch(revision) })
}

/** A hook in its full view (to edit it). */
async function getHook(id: number) {
  return (await client.get<Hook>(`/hooks/${id}`)) as Hook
}

async function createHook(payload: HookRequest) {
  return (await client.post<Hook, HookRequest>("/hooks", payload)) as Hook
}

async function updateHook(id: number, payload: HookRequest) {
  return replace<Hook, HookRequest>(`/hooks/${id}`, payload)
}

async function removeHook(id: number) {
  return client.delete(`/hooks/${id}`)
}

async function createUser(payload: UserRequest) {
  return (await client.post<User, UserRequest>("/users", payload)) as User
}

async function updateUser(id: number, payload: UserRequest) {
  return replace<User, UserRequest>(`/users/${id}`, payload)
}

async function removeUser(id: number) {
  await client.delete(`/users/${id}`)
}

/**
 * Reloads the device drivers from their sources (on every cluster member).
 */
async function reloadDrivers() {
  await client.post<null, null>("/device-drivers/reload", null)
}

/** All the Vault instances (the choices of the Vault-backed fields). */
async function fetchAllVaultInstances() {
  return listAll<Schemas["VaultInstanceBrief"]>("/vault-instances", { sort: "name" })
}

/** A Vault instance in its full view (to edit it). */
async function getVaultInstance(id: number) {
  return (await client.get<VaultInstance>(`/vault-instances/${id}`)) as VaultInstance
}

async function createVaultInstance(payload: VaultInstanceRequest) {
  return (await client.post<VaultInstance, VaultInstanceRequest>("/vault-instances", payload)) as VaultInstance
}

async function updateVaultInstance(id: number, payload: VaultInstanceRequest, revision?: number | null) {
  return replace<VaultInstance, VaultInstanceRequest>(`/vault-instances/${id}`, payload, etagOf({ revision: revision ?? undefined }))
}

async function removeVaultInstance(id: number, revision?: number | null) {
  return client.delete(`/vault-instances/${id}`, { headers: ifMatch(revision) })
}

/** Tries to log in to a Vault instance definition which isn't saved (secrets included). */
async function testVaultInstance(payload: VaultInstanceRequest) {
  return (await client.post<VaultConnectionTest, VaultInstanceRequest>("/vault-instances/test", payload)) as VaultConnectionTest
}

/** Tries to log in to a saved Vault instance. */
async function testSavedVaultInstance(id: number) {
  return (await client.post<VaultConnectionTest, null>(`/vault-instances/${id}/test`, null)) as VaultConnectionTest
}

async function getAllClusterMembers() {
  return list<ClusterMember>("/system/cluster/members", { view: "full" })
}

export default {
  createApiToken,
  removeApiToken,
  fetchAllCredentialSets,
  getCredentialSet,
  createCredentialSet,
  updateCredentialSet,
  removeCredentialSet,
  fetchAllDomains,
  getDomain,
  createDomain,
  updateDomain,
  removeDomain,
  getHook,
  createHook,
  updateHook,
  removeHook,
  createUser,
  updateUser,
  removeUser,
  reloadDrivers,
  fetchAllVaultInstances,
  getVaultInstance,
  createVaultInstance,
  updateVaultInstance,
  removeVaultInstance,
  testVaultInstance,
  testSavedVaultInstance,
  getAllClusterMembers,
}
