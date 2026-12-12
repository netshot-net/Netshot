import { createContext, use } from "react"

import { Device, DeviceDriver } from "@/types"

export type DeviceContextType = {
  device: Device
  driver: DeviceDriver
  isLoading: boolean
  isDisabled?: boolean
}

export const DeviceContext = createContext<DeviceContextType>(null!)
export const useDevice = () => use(DeviceContext)
