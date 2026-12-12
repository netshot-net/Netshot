import { PropsWithChildren, useMemo } from "react";

import { DeviceStatus } from "@/types";

import { DeviceContext, DeviceContextType } from "./device";

export default function DeviceProvider(
  props: PropsWithChildren<DeviceContextType>
) {
  const { children, device, driver, isLoading } = props;

  const isDisabled = useMemo(
    () => device?.status === DeviceStatus.Disabled,
    [device]
  );

  const ctx = { device, driver, isLoading, isDisabled };

  return (
    <DeviceContext value={ctx}>{children}</DeviceContext>
  );
}
