import { useApi } from '../../api/useApi'
import { InvoicesTable } from '../../components/AdminTables'
import { DataState } from '../../components/ui'

export default function AdminInvoices() {
  const state = useApi('/api/admin/invoices')
  return (
    <DataState state={state} empty="No invoices have been issued yet.">
      {(list) => <InvoicesTable invoices={list} />}
    </DataState>
  )
}
