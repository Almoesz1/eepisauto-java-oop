package eepisauto;

import static org.junit.jupiter.api.Assertions.*;

import eepisauto.exception.InsufficientBalanceException;
import eepisauto.exception.InvalidTransactionException;
import eepisauto.exception.OutOfStockException;
import eepisauto.model.finance.BankAccount;
import eepisauto.model.finance.PaymentBreakdown;
import eepisauto.model.finance.PromoCode;
import eepisauto.model.finance.ServicePackage;
import eepisauto.model.finance.Transaction;
import eepisauto.model.finance.TransactionReceipt;
import eepisauto.model.user.Customer;
import eepisauto.model.user.DealerAdmin;
import eepisauto.model.user.GoldCustomer;
import eepisauto.model.user.RegularCustomer;
import eepisauto.model.user.SilverCustomer;
import eepisauto.model.vehicle.ElectricCar;
import eepisauto.model.vehicle.GasCar;
import eepisauto.model.vehicle.HydrogenCar;
import eepisauto.model.vehicle.Vehicle;
import eepisauto.service.CustomerFactory;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;

/**
 * Suite uji otomatis JUnit 5 yang memverifikasi hierarki {@code User}/{@code Customer}/{@code DealerAdmin},
 * Strict Encapsulation, Template Method, Method Overloading, {@link PromoCode}, {@link BankAccount},
 * serta Custom Exception Hierarchy.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
class CustomerAndTransactionTest {

    @Test
    void customerFactoryAssignsCorrectTier() throws Exception {
        Customer regular = CustomerFactory.createCustomer("1", "Andi", 500_000_000.0);
        Customer silver = CustomerFactory.createCustomer("2", "Budi", 1_500_000_000.0);
        Customer gold = CustomerFactory.createCustomer("3", "Citra", 4_000_000_000.0);

        assertTrue(regular instanceof RegularCustomer);
        assertTrue(silver instanceof SilverCustomer);
        assertTrue(gold instanceof GoldCustomer);
        assertEquals(0.0, regular.calculateDiscount(1_000_000_000.0), 0.01);
        assertEquals(30_000_000.0, silver.calculateDiscount(1_000_000_000.0), 0.01);
        assertEquals(80_000_000.0, gold.calculateDiscount(1_000_000_000.0), 0.01);
        assertEquals(1_000_000.0, regular.getDailyRewardAmount(), 0.01);
        assertEquals(10_000_000.0, silver.getDailyRewardAmount(), 0.01);
        assertEquals(50_000_000.0, gold.getDailyRewardAmount(), 0.01);
    }

    @Test
    void garageAndApplyBonusAreStrictlyEncapsulated() throws Exception {
        Customer customer = CustomerFactory.createCustomer("1", "Reza", 5_000_000_000.0);
        Vehicle ev = new ElectricCar("Hyundai", "Ioniq 5 N", 1_300_000_000.0, 2, "Blue", 84, 450);

        assertThrows(UnsupportedOperationException.class, () -> customer.getGarageVehicles().add(ev));
        assertThrows(NoSuchMethodException.class, () -> Customer.class.getMethod("getGarage"));

        Method applyBonus = Customer.class.getDeclaredMethod("applyBonus", double.class);
        assertTrue(Modifier.isProtected(applyBonus.getModifiers()));
        assertFalse(Modifier.isPublic(applyBonus.getModifiers()));
    }

    @Test
    void bankAccountRejectsNonFiniteAndNonPositiveAmounts() {
        assertThrows(IllegalArgumentException.class, () -> new BankAccount(-1.0));
        assertThrows(IllegalArgumentException.class, () -> new BankAccount(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new BankAccount(Double.POSITIVE_INFINITY));

        BankAccount acc = new BankAccount(1_000_000.0);
        assertThrows(InvalidTransactionException.class, () -> acc.deposit(0));
        assertThrows(InvalidTransactionException.class, () -> acc.deposit(-500));
        assertThrows(InvalidTransactionException.class, () -> acc.deposit(Double.NaN));
        assertThrows(InvalidTransactionException.class, () -> acc.deposit(Double.POSITIVE_INFINITY));
        assertThrows(InvalidTransactionException.class, () -> acc.withdraw(0));
        assertThrows(InvalidTransactionException.class, () -> acc.withdraw(Double.NaN));
        assertThrows(InsufficientBalanceException.class, () -> acc.withdraw(2_000_000.0));
    }

    @Test
    void paymentBreakdownRejectsInvalidNumericValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentBreakdown(-1, 0, null, 0, 0.05, 0, 0, "-"));
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentBreakdown(100, 0, null, 0, 1.5, 0, 100, "-"));
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentBreakdown(Double.NaN, 0, null, 0, 0.05, 0, 100, "-"));
    }

    @Test
    void overloadedBuyVehicleAppliesPromoGoldCashbackAndInterfaceReceiptDetails() throws Exception {
        Customer gold = CustomerFactory.createCustomer("CUST-001", "Reza", 5_000_000_000.0);
        Vehicle ev = new ElectricCar("Tesla", "Model S", 2_000_000_000.0, 2, "Black", 100, 600);

        Transaction tx = gold.buyVehicle(ev, "GREENEV");
        assertNotNull(tx.getInvoiceId());
        assertTrue(tx.getBreakdown().hasPromo());
        assertEquals("GREENEV", tx.getBreakdown().getPromoCodeUsed());
        assertEquals(1, ev.getStock());
        assertEquals(1, gold.getGarageSize());
        assertEquals(2_000_000_000.0, gold.getTotalAssetValue(), 0.01);
        assertEquals(100_000_000.0, gold.getTotalEstimatedTax(), 0.01);

        double expectedNet = 2_000_000_000.0 - 160_000_000.0 - 50_000_000.0;
        double expectedTotal = expectedNet * 1.05;
        double expectedCashback = expectedTotal * 0.02;
        assertEquals(expectedTotal, tx.getAmount(), 0.01);
        assertEquals(5_000_000_000.0 - expectedTotal + expectedCashback, gold.getBankBalance(), 1.0);

        String receipt = TransactionReceipt.generateReceipt(gold, ev, tx);
        assertTrue(receipt.contains(tx.getInvoiceId()));
        assertTrue(receipt.contains("Promo (GREENEV)"));
        assertTrue(receipt.contains("Pengisian  :"));
        assertTrue(receipt.contains("Sertifikasi:"));
    }

    @Test
    void promoCodeRulesAndParsingWorkAccurately() throws Exception {
        Vehicle cheapEv = new ElectricCar("Wuling", "Mini EV", 120_000_000.0, 2, "White", 25, 200);
        Vehicle fcev = new HydrogenCar("Toyota", "Mirai", 1_150_000_000.0, 2, "Blue", 5.6, 647);
        Vehicle gas = new GasCar("BMW", "M3", 2_200_000_000.0, 2, "Green", 3000, "8-Speed AT");

        assertEquals(PromoCode.EEPIS10, PromoCode.parse("  eepis10 "));
        assertEquals(220_000_000.0, PromoCode.EEPIS10.calculateDiscount(gas), 0.01);

        assertEquals(30_000_000.0, PromoCode.GREENEV.calculateDiscount(cheapEv), 0.01);
        assertEquals(50_000_000.0, PromoCode.GREENEV.calculateDiscount(fcev), 0.01);
        assertThrows(InvalidTransactionException.class, () -> PromoCode.GREENEV.calculateDiscount(gas));

        assertEquals(50_000_000.0, PromoCode.VIP50JT.calculateDiscount(gas), 0.01);
        assertThrows(InvalidTransactionException.class, () -> PromoCode.VIP50JT.calculateDiscount(fcev));
        assertThrows(InvalidTransactionException.class, () -> PromoCode.parse("   "));
    }

    @Test
    void customExceptionHierarchyTriggersProperly() throws Exception {
        Customer poor = CustomerFactory.createCustomer("1", "Budi", 100_000_000.0);
        Vehicle gas = new GasCar("BMW", "M3", 2_000_000_000.0, 1, "Green", 3000, "8-Speed Auto");
        Vehicle soldOut = new GasCar("Honda", "Civic Type R", 1_400_000_000.0, 0, "White", 2000, "6-Speed MT");

        InsufficientBalanceException ex = assertThrows(InsufficientBalanceException.class, () -> poor.buyVehicle(gas));
        assertTrue(ex.getShortfall() > 0);

        assertThrows(OutOfStockException.class, () -> poor.buyVehicle(soldOut));
        assertThrows(InvalidTransactionException.class, () -> poor.buyVehicle(gas, "INVALID"));
        assertThrows(InvalidTransactionException.class, () -> poor.buyVehicle(gas, "GREENEV"));
        assertThrows(InvalidTransactionException.class, () -> poor.serviceVehicle(gas));
        assertThrows(InvalidTransactionException.class, () -> poor.tradeInVehicle(gas));

        poor.claimDailyReward();
        assertThrows(InvalidTransactionException.class, poor::claimDailyReward);
    }

    @Test
    void overloadedServiceAndTradeInAndDealerAdminWork() throws Exception {
        Customer silver = CustomerFactory.createCustomer("2", "Mustofa", 2_500_000_000.0);
        Vehicle car1 = new GasCar("Toyota", "GR Yaris", 850_000_000.0, 2, "Red", 1600, "6-Speed MT");
        Vehicle car2 = new ElectricCar("BYD", "Seal", 720_000_000.0, 2, "Blue", 82, 580);

        silver.buyVehicle(car1);
        silver.buyVehicle(car2);
        assertEquals(2, silver.getGarageSize());

        Transaction s1 = silver.serviceVehicle(car1);
        Transaction s2 = silver.serviceVehicle(car1, ServicePackage.PREMIUM);
        assertEquals(2_500_000.0, s1.getAmount(), 0.01);
        assertEquals(3_750_000.0, s2.getAmount(), 0.01);

        double balanceBeforeSell = silver.getBankBalance();
        Transaction soldByIndex = silver.tradeInVehicle(0);
        assertEquals(1, silver.getGarageSize());
        assertEquals(balanceBeforeSell + soldByIndex.getAmount(), silver.getBankBalance(), 0.01);

        Transaction soldByRef = silver.tradeInVehicle(car2);
        assertTrue(silver.isGarageEmpty());
        assertTrue(soldByRef.getAmount() > 0);

        DealerAdmin admin = CustomerFactory.createAdmin("ADM-1", "Admin PENS", "Operations");
        assertEquals("Dealer Admin", admin.getRoleLabel());
        admin.restockVehicle(car1, 4);
        assertEquals(5, car1.getStock());
    }
}
