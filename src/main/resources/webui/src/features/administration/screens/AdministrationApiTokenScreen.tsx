import { ApiToken } from "@/api/admin"
import { useListAll } from "@/hooks/useListAll"
import { DataTable, EmptyResult, Search } from "@/components"
import { Tooltip } from "@/components/ui/tooltip"
import { Level } from "@/types"
import { useSearchQuery, useUserLevelOptions } from "@/hooks"
import { useLocalization } from "@/i18n"
import { Badge, Button, Heading, IconButton, Skeleton, Spacer, Stack, Text } from "@chakra-ui/react"
import { createColumnHelper } from "@tanstack/react-table"
import { useMemo, useState } from "react"
import { LuPlus, LuTrash } from "react-icons/lu"
import { useTranslation } from "react-i18next"
import AddApiTokenTrigger from "../components/AddApiTokenTrigger"
import RemoveApiTokenTrigger from "../components/RemoveApiTokenTrigger"
import { QUERIES } from "../constants"
import TableButtonStack from "../components/TableButtonStack"

const columnHelper = createColumnHelper<ApiToken>()

export default function AdministrationApiTokenScreen() {
  const { t } = useTranslation()
  const { formatDate, formatDateTime } = useLocalization()
  const [now] = useState(() => new Date())
  const searchBox = useSearchQuery()
  const userLevelOptions = useUserLevelOptions()

  const { rows: data, isPending } = useListAll<ApiToken>(
    [QUERIES.ADMIN_API_TOKENS],
    "/api-tokens",
    { q: searchBox.query, sort: "description" }
  )

  const isSearching = Boolean(searchBox.query?.trim())

  const columns = useMemo(
    () => [
      columnHelper.accessor("description", {
        cell: (info) => <Text>{info.getValue()}</Text>,
        header: t("common.description"),
        enableSorting: true,
        size: 20000,
      }),
      columnHelper.accessor("level", {
        cell: (info) => <Text>{userLevelOptions.getByValue(info.getValue() as Level)?.label}</Text>,
        header: t("user.permissionLevel"),
        enableSorting: true,
        size: 10000,
        minSize: 200,
      }),
      columnHelper.accessor("expirationDate", {
        cell: (info) => {
          const date = info.getValue()
          if (!date) {
            return <Text>{t("common.never")}</Text>
          }
          return (
            <Stack direction="row" alignItems="center" gap="2">
              <Tooltip content={formatDateTime(date)}>
                <Text>{formatDate(date)}</Text>
              </Tooltip>
              {date <= now && <Badge colorPalette="red">{t("api.expiration.expired")}</Badge>}
            </Stack>
          )
        },
        header: t("api.expiration.label"),
        enableSorting: true,
        size: 10000,
        minSize: 200,
      }),
      columnHelper.display({
        id: "actions",
        cell: (info) => {
          const apiToken = info.row.original

          return (
            <TableButtonStack>
              <Tooltip content={t("common.remove")}>
                <RemoveApiTokenTrigger apiToken={apiToken}>
                  <IconButton aria-label={t("api.removeToken")} variant="frame">
                    <LuTrash />
                  </IconButton>
                </RemoveApiTokenTrigger>
              </Tooltip>
            </TableButtonStack>
          )
        },
        header: "",
        meta: {
          align: "right",
        },
        size: 100,
        minSize: 50,
      }),
    ],
    [t, userLevelOptions, formatDate, formatDateTime, now]
  )

  return (
    <>
      <Stack gap="6" p="9" flex="1" overflow="auto">
        <Stack gap="1">
          <Heading as="h1" fontSize="4xl">
            {t("api.tokens")}
          </Heading>
          <Text fontSize="sm" color="grey.400">
            {t("api.tokensDescription")}
          </Text>
        </Stack>
        <Stack direction="row" gap="3">
          <Search
            placeholder={t("common.searchPlaceholder")}
            onQuery={searchBox.onQuery}
            onClear={searchBox.onQueryClear}
            w="30%"
          />
          <Spacer />
          <AddApiTokenTrigger>
            <Button variant="primary">
              <LuPlus />
              {t("common.create")}
            </Button>
          </AddApiTokenTrigger>
        </Stack>
        {isPending ? (
          <Stack gap="3">
            <Skeleton h="60px"></Skeleton>
            <Skeleton h="60px"></Skeleton>
            <Skeleton h="60px"></Skeleton>
            <Skeleton h="60px"></Skeleton>
          </Stack>
        ) : (
          <>
            {data?.length > 0 ? (
              <DataTable columns={columns} data={data} loading={isPending} />
            ) : isSearching ? (
              <Text>{t("common.noResults")}</Text>
            ) : (
              <EmptyResult
                title={t("api.none")}
                description={t("api.canCreate")}
              >
                <AddApiTokenTrigger>
                  <Button variant="outline">
                    <LuPlus />
                    {t("common.create")}
                  </Button>
                </AddApiTokenTrigger>
              </EmptyResult>
            )}
          </>
        )}
      </Stack>
    </>
  )
}
