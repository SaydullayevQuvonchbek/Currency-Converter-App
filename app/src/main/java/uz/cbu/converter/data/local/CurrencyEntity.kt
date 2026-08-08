package uz.cbu.converter.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import uz.cbu.converter.data.model.Currency

@Entity(tableName = "currencies")
data class CurrencyEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "Code") val code: String,
    @ColumnInfo(name = "Ccy") val ccy: String,
    @ColumnInfo(name = "CcyNm_RU") val ccyNmRu: String,
    @ColumnInfo(name = "CcyNm_UZ") val ccyNmUz: String,
    @ColumnInfo(name = "CcyNm_UZC") val ccyNmUzc: String,
    @ColumnInfo(name = "CcyNm_EN") val ccyNmEn: String,
    @ColumnInfo(name = "Nominal") val nominal: String,
    @ColumnInfo(name = "Rate") val rate: String,
    @ColumnInfo(name = "Diff") val diff: String,
    @ColumnInfo(name = "Date") val date: String
) {
    companion object {
        fun fromCurrency(c: Currency) = CurrencyEntity(
            id = c.id,
            code = c.Code,
            ccy = c.Ccy,
            ccyNmRu = c.CcyNm_RU,
            ccyNmUz = c.CcyNm_UZ,
            ccyNmUzc = c.CcyNm_UZC,
            ccyNmEn = c.CcyNm_EN,
            nominal = c.Nominal,
            rate = c.Rate,
            diff = c.Diff,
            date = c.Date
        )
    }
}
