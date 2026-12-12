import { LuChevronDown } from "react-icons/lu"
import { Collapsible, IconButton, Separator, Stack, StackProps } from "@chakra-ui/react"
import { PropsWithChildren, createContext, use, useCallback, useMemo, useState } from "react"
import { useTranslation } from "react-i18next"

const ExpandablePanelContext = createContext<{
  toggle(): void
  isCollapsed: boolean
}>(null!)

const useExpandablePanel = () => use(ExpandablePanelContext)

function Header(props: PropsWithChildren) {
  const { children } = props
  const { t } = useTranslation()
  const ctx = useExpandablePanel()
  const transform = useMemo(() => (ctx.isCollapsed ? "rotate(-90deg)" : ""), [ctx])

  return (
    <Stack direction="row" gap="3" alignItems="center" p="3" onClick={ctx.toggle} cursor="pointer">
      <IconButton
        size="sm"
        variant="ghost"
        colorPalette="green"
        aria-label={t("common.open")}
        transform={transform}
      >
        <LuChevronDown />
      </IconButton>
      {children}
    </Stack>
  )
}

function Content(props: PropsWithChildren) {
  const { children } = props
  const ctx = useExpandablePanel()

  return (
    <Collapsible.Root open={!ctx.isCollapsed}>
      <Collapsible.Content>
        <Separator />
        <Stack direction="row" gap="3" p="6">
          {children}
        </Stack>
      </Collapsible.Content>
    </Collapsible.Root>
  )
}

function ExpandablePanel(props: PropsWithChildren<StackProps>) {
  const { children, ...other } = props
  const [isCollapsed, setIsCollapsed] = useState<boolean>(true)

  const toggle = useCallback(() => {
    setIsCollapsed((prev) => !prev)
  }, [])

  const ctx = useMemo(
    () => ({
      toggle,
      isCollapsed,
    }),
    [toggle, isCollapsed]
  )

  return (
    <ExpandablePanelContext value={ctx}>
      <Stack borderWidth="1px" borderColor="grey.100" borderRadius="2xl" gap="0" {...other}>
        {children}
      </Stack>
    </ExpandablePanelContext>
  )
}

export default Object.assign(ExpandablePanel, {
  Header,
  Content,
})
