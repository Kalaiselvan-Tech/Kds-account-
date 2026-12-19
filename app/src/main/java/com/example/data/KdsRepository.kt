package com.example.data

import kotlinx.coroutines.flow.Flow

class KdsRepository(private val dao: KdsDao) {
  val packages: Flow<List<PackageEntity>> = dao.observePackages()
  val customers: Flow<List<CustomerEntity>> = dao.observeCustomers()
  val receipts: Flow<List<ReceiptEntity>> = dao.observeReceipts()
  val account: Flow<AccountEntity?> = dao.observeAccount()

  suspend fun ensureDefaultPackages() {
    if (dao.countPackages() == 0) {
      dao.insertPackages(DEFAULT_PACKAGES)
    }
  }

  suspend fun saveAccount(account: AccountEntity) = dao.saveAccount(account.copy(id = 1))

  suspend fun clearAccount() = dao.clearAccount()

  suspend fun savePackage(pkg: PackageEntity) = dao.insertPackage(pkg)

  suspend fun deletePackage(id: String) = dao.deletePackageById(id)

  suspend fun saveCustomer(customer: CustomerEntity) = dao.insertCustomer(customer)

  suspend fun deleteCustomer(id: String) = dao.deleteCustomerById(id)

  suspend fun logReceipt(receipt: ReceiptEntity) = dao.insertReceipt(receipt)

  suspend fun importReceipts(receipts: List<ReceiptEntity>) = dao.insertReceipts(receipts)

  suspend fun deleteReceipt(id: Long) = dao.deleteReceiptById(id)

  suspend fun restoreBackup(
    packages: List<PackageEntity>,
    customers: List<CustomerEntity>,
    receipts: List<ReceiptEntity>,
    account: AccountEntity? = null,
  ) = dao.replaceAllData(packages, customers, receipts, account)

  suspend fun clearAllAndResetDefaults() = dao.clearAndResetDefaults(DEFAULT_PACKAGES)
}
