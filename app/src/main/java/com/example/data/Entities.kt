package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object ServiceType {
  const val CABLE_TV = "Cable TV"
  const val INTERNET = "Internet"
  val ALL = listOf(CABLE_TV, INTERNET)
}

object CustomerStatus {
  const val PAID = "Paid"
  const val PENDING = "Pending"
  const val DISCONNECTED = "Disconnected"
  val ALL = listOf(PENDING, PAID, DISCONNECTED)
}

object PaymentMode {
  const val CASH = "Cash"
  const val UPI = "UPI"
  const val ONLINE = "Online"
  val ALL = listOf(CASH, UPI, ONLINE)
}

@Entity(tableName = "packages")
data class PackageEntity(
  @PrimaryKey val id: String,
  val name: String,
  val service: String,
  val price: Double,
  val days: Int = 30,
)

@Entity(tableName = "customers")
data class CustomerEntity(
  @PrimaryKey val id: String,
  val name: String,
  val phone: String,
  val village: String,
  val service: String,
  val boxNo: String = "",
  val connNo: String = "",
  val userId: String = "",
  val userPass: String = "",
  val vlanId: String = "",
  val packageId: String = "",
  val packageName: String = "",
  val amount: Double = 0.0,
  val billDate: String = "",
  val status: String = CustomerStatus.PENDING,
  val pendingMonths: Int = 1,
  val payMode: String = PaymentMode.CASH,
  val notes: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
) {
  val totalDue: Double
    get() = if (status == CustomerStatus.PENDING) amount * pendingMonths.coerceAtLeast(1) else amount
}

@Entity(tableName = "receipts")
data class ReceiptEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val time: String,
  val name: String,
  val phone: String,
  val type: String,
  val amount: Double,
  val customerId: String = "",
  val payMode: String = PaymentMode.CASH,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "account_profile")
data class AccountEntity(
  @PrimaryKey val id: Int = 1,
  val businessName: String,
  val ownerName: String = "",
  val description: String = "",
  val phone: String,
  val email: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
)

val DEFAULT_PACKAGES = listOf(
  PackageEntity(id = "pkg_c1", name = "Cable Basic HD", service = ServiceType.CABLE_TV, price = 250.0, days = 30),
  PackageEntity(id = "pkg_c2", name = "Cable Family Pack", service = ServiceType.CABLE_TV, price = 300.0, days = 30),
  PackageEntity(id = "pkg_i1", name = "Fiber 50 Mbps", service = ServiceType.INTERNET, price = 499.0, days = 30),
  PackageEntity(id = "pkg_i2", name = "Fiber 100 Mbps", service = ServiceType.INTERNET, price = 699.0, days = 30),
)
