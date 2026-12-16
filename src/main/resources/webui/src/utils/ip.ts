const IPV4_PATTERN = /^(?:(?:25[0-5]|2[0-4]\d|[01]?\d?\d)\.){3}(?:25[0-5]|2[0-4]\d|[01]?\d?\d)$/

/** The biggest subnets which can be scanned. */
const MIN_SCAN_LENGTH_V4 = 22
const MIN_SCAN_LENGTH_V6 = 118

export function isIpv4(text: string): boolean {
  return IPV4_PATTERN.test(text)
}

/** Whether a text is an IPv6 address, without zone (an IPv4-mapped one isn't accepted, as by the server). */
export function isIpv6(text: string): boolean {
  if (!/^[0-9A-Fa-f:.]*:[0-9A-Fa-f:.]*$/.test(text) || !URL.canParse(`http://[${text}]`)) {
    return false
  }
  return !new URL(`http://[${text}]`).hostname.startsWith("[::ffff:")
}

/**
 * Whether an IP address is a unicast one, which a host can have on the network: not a loopback,
 * unspecified, multicast, broadcast, reserved or IPv6 link-local one (as checked by the server).
 */
export function isUnicast(address: string): boolean {
  if (!address.includes(":")) {
    const first = +address.split(".")[0]
    return first > 0 && first !== 127 && first < 224
  }
  const { hostname } = new URL(`http://[${address}]`)
  return !hostname.startsWith("[ff") && !/^\[fe[89ab]/.test(hostname) && !/^\[::([0-9a-f]+(:[0-9a-f]+)?)?\]$/.test(hostname)
}

/** Whether a text is an IP subnet (address/length). */
export function isSubnet(text: string): boolean {
  const [address, length, ...rest] = text.split("/")
  if (rest.length > 0 || !/^\d{1,3}$/.test(length ?? "")) {
    return false
  }
  return (isIpv4(address) && +length <= 32) || (isIpv6(address) && +length <= 128)
}

/** Whether a text is an IP address or a subnet which is small enough to be scanned. */
export function isScannable(text: string): boolean {
  if (isIpv4(text) || isIpv6(text)) {
    return isUnicast(text)
  }
  return isSubnet(text) && isUnicast(text.split("/")[0]) && +text.split("/")[1] >= (text.includes(":") ? MIN_SCAN_LENGTH_V6 : MIN_SCAN_LENGTH_V4)
}

/** Writes a host in a URL: an IPv6 address is enclosed in brackets. */
export function urlHost(host: string): string {
  return host.includes(":") ? `[${host}]` : host
}
