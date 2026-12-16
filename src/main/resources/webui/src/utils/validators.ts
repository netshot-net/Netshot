import i18n from "@/i18n"
import { tKey, type TranslationKey } from "@/i18n/tKey"
import { isIpv4, isIpv6, isScannable, isScopedIpv6, isUnicast } from "./ip"

// The last label can't be a number: such a text would be read as an IPv4 address
const HOSTNAME_PATTERN =
  /^(?=.{1,253}$)(?!(?:.*\.)?(?:\d+|0[xX][0-9a-fA-F]*)$)(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\.)*[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?$/

function isHostAddress(value: string): boolean {
  if (isIpv4(value) || isScopedIpv6(value)) {
    return isUnicast(value.split("%")[0])
  }
  return HOSTNAME_PATTERN.test(value) && !/^(.+\.)?localhost$/i.test(value)
}

/** Builds a rule from a check of the value; an empty value is left to the "required" rule. */
function rule(check: (value: string) => boolean, message: TranslationKey) {
  return {
    validate: (value?: string | null) => !value || check(value) || i18n.t(message),
  }
}

export default {
  ipv4(message?: TranslationKey) {
    return rule((value) => isIpv4(value) && isUnicast(value), message || tKey("common.thisIsNotAValidIpv4Address"))
  },
  ipv6(message?: TranslationKey) {
    return rule((value) => isIpv6(value) && isUnicast(value), message || tKey("common.thisIsNotAValidIpv6Address"))
  },
  // An IP address or a subnet to scan
  scannable(message?: TranslationKey) {
    return rule(isScannable, message || tKey("network.thisIsNotASubnetToScan"))
  },
  // Accepts an IPv4 literal, an IPv6 literal (with a zone for a link-local one), or a hostname/FQDN
  // (the mgmt/connect address is resolved lazily at connect time, so this is a syntax-only check).
  hostOrIp(message?: TranslationKey) {
    return rule(isHostAddress, message || tKey("common.thisIsNotAValidIpAddressOrHostname"))
  },
}
