import { Icon } from "@chakra-ui/react"
import { LuFolder, LuFolderOpen } from "react-icons/lu"
import { isScript, ScriptFolder } from "@/utils"
import { Box, BoxProps, Collapsible, Flex, Stack, Text } from "@chakra-ui/react"
import { MouseEvent } from "react"
import ScriptOrFolderItem from "./ScriptOrFolderItem"
import { useTreeScript } from "./TreeScriptProvider"

export type ScriptFolderItemProps = {
  folder: ScriptFolder
} & BoxProps

export default function ScriptFolderItem(props: ScriptFolderItemProps) {
  const { folder, ...other } = props

  const ctx = useTreeScript()
  const isOpen = ctx.isFolderOpen(folder.path)

  function toggleCollapse(evt?: MouseEvent) {
    evt?.stopPropagation()
    ctx.toggleFolderOpen(folder.path)
    ctx.onFolderSelect?.(folder.path)
  }

  return (
    <Box {...other}>
      <Stack direction="column" gap="0" onClick={toggleCollapse}>
        <Flex
          borderRadius="xl"
          transition="all .2s ease"
          pl="2"
          ml="-2"
          cursor="pointer"
          h="40px"
          alignItems="center"
          _hover={{
            bg: "grey.50",
          }}
        >
          <Stack direction="row" gap="3" alignItems="center">
            <Icon color="green.600" size="md">
              {isOpen ? <LuFolderOpen /> : <LuFolder />}
            </Icon>
            <Text>{folder?.name}</Text>
          </Stack>
        </Flex>
        <Collapsible.Root open={isOpen}>
          <Collapsible.Content>
            <Stack direction="column" gap="0">
              {folder?.children?.map((child) => (
                <ScriptOrFolderItem
                  pl="4"
                  item={child}
                  key={isScript(child) ? child?.id : child?.name}
                />
              ))}
            </Stack>
          </Collapsible.Content>
        </Collapsible.Root>
      </Stack>
    </Box>
  )
}
