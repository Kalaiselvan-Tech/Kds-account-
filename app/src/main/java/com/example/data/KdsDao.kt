package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface KdsDao {
  // Packages
  @Query("SELECT * FROM packages ORDER BY service ASC, price ASC")
  fun observePackages(): Flow<List<PackageEntity>>

  @Query("SELECT COUNT(*) FROM packages")
  suspend fun countPackages(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPackage(pkg: PackageEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPackages(packages: List<PackageEntity>)

  @Query("DELETE FROM packages WHERE id = :id")
  suspend fun deletePackageById(id: String)

  @Query("DELETE FROM packages")
  suspend fun clearPackages()

  // Customers
  @Query("SELECT * FROM customers ORDER BY updatedAt DESC")
  fun observeCustomers(): Flow<List<CustomerEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCustomer(customer: CustomerEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCustomers(customers: List<CustomerEntity>)

  @Query("DELETE FROM customers WHERE id = :id")
  suspend fun deleteCustomerById(id: String)

  @Query("DELETE FROM customers")
  suspend fun clearCustomers()

  // Receipts
  @Query("SELECT * FROM receipts ORDER BY createdAt DESC, id DESC")
  fun observeReceipts(): Flow<List<ReceiptEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReceipt(receipt: ReceiptEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReceipts(receipts: List<ReceiptEntity>)

  @Query("DELETE FROM receipts WHERE id = :id")
  suspend fun deleteReceiptById(id: Long)

  @Query("DELETE FROM receipts")
  suspend fun clearReceipts()

  // Business Account Profile
  @Query("SELECT * FROM account_profile WHERE id = 1 LIMIT 1")
  fun observeAccount(): Flow<AccountEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun saveAccount(account: AccountEntity)

  @Query("DELETE FROM account_profile")
  suspend fun clearAccount()

  @Transaction
  suspend fun replaceAllData(
    packages: List<PackageEntity>,
    customers: List<CustomerEntity>,
    receipts: List<ReceiptEntity>,
    account: AccountEntity? = null,
  ) {
    clearPackages()
    clearCustomers()
    clearReceipts()
    if (packages.isNotEmpty()) insertPackages(packages)
    if (customers.isNotEmpty()) insertCustomers(customers)
    if (receipts.isNotEmpty()) insertReceipts(receipts)
    if (account != null) saveAccount(account)
  }

  @Transaction
  suspend fun clearAndResetDefaults(defaultPackages: List<PackageEntity>) {
    clearCustomers()
    clearReceipts()
    clearPackages()
    insertPackages(defaultPackages)
  }
}
