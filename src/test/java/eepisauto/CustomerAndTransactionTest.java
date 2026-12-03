package eepisauto;

import static org.junit.jupiter.api.Assertions.*;

import eepisauto.exception.InsufficientBalanceException;
import eepisauto.exception.InvalidTransactionException;
import eepisauto.exception.OutOfStockException;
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
import eepisauto.model.vehicle.Vehicle;
import eepisauto.service.CustomerFactory;
import org.junit.jupiter.api.Test;

/**
 * Unit test yang memverifikasi hierarki {@code User}/{@code Customer}/{@code DealerAdmin},
 * Strict Encapsulation, Template Method, Method Overloading, dan Custom Exception Hierarchy.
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
        assertEquals(1_000_000.0, regular.getDailyRewardAmount(), 0.01);
        assertEquals(10_000_000.0, silver.getDailyRewardAmount(), 0.01);
        assertEquals(50_000_000.0, gold.getDailyRewardAmount(), 0.01);
    }

    @Test
    void garageIsStrictlyEncapsulatedAsUnmodifiable() throws Exception {
        Customer customer = CustomerFactory.createCustomer("1", "Reza", 5_000_000_000.0);
        Vehicle ev = new ElectricCar("Hyundai", "Ioniq 5 N", 1_300_000_000.0, 2, "Blue", 84, 450);

        assertThrows(UnsupportedOperationException.class, () -> customer.getGarageVehicles().add(ev));
    }

    @Test
    void overloadedBuyVehicleAppliesPromoAndGoldCashback() throws Exception {
        Customer gold = CustomerFactory.createCustomer("3125600061", "Reza", 5_000_000_000.0);
        Vehicle ev = new ElectricCar("Tesla", "Model S", 2_000_000_000.0, 2, "Black", 100, 600);

        // Overloaded buyVehicle(vehicle, promoCode)
        Transaction tx = gold.buyVehicle(ev, "GREENEV");
        assertNotNull(tx.getInvoiceId());
        assertTrue(tx.getBreakdown().hasPromo());
        assertEquals("GREENEV", tx.getBreakdown().getPromoCodeUsed());
        assertEquals(1, ev.getStock());
        assertEquals(1, gold.getGarage().size());

        // Gold gets 8% tier discount + Rp 50 Jt GREENEV + 5% EV tax + 2% cashback credited back
        double expectedNet = 2_000_000_000.0 - 160_000_000.0 - 50_000_000.0;
        double expectedTotal = expectedNet * 1.05;
        double expectedCashback = expectedTotal * 0.02;
        assertEquals(expectedTotal, tx.getAmount(), 0.01);
        assertEquals(5_000_000_000.0 - expectedTotal + expectedCashback, gold.getBankBalance(), 1.0);

        String receipt = TransactionReceipt.generateReceipt(gold, ev, tx);
        assertTrue(receipt.contains(tx.getInvoiceId()));
        assertTrue(receipt.contains("Promo (GREENEV)"));
    }

    @Test
    void customExceptionHierarchyTriggersProperly() throws Exception {
        Customer poor = CustomerFactory.createCustomer("1", "Budi", 100_000_000.0);
        Vehicle gas = new GasCar("BMW", "M3", 2_000_000_000.0, 1, "Green", 3000, "8-Speed Auto");
        Vehicle soldOut = new GasCar("Honda", "Civic Type R", 1_400_000_000.0, 0, "White", 2000, "6-Speed MT");

        // InsufficientBalanceException
        InsufficientBalanceException ex = assertThrows(InsufficientBalanceException.class, () -> poor.buyVehicle(gas));
        assertTrue(ex.getShortfall() > 0);

        // OutOfStockException
        assertThrows(OutOfStockException.class, () -> poor.buyVehicle(soldOut));

        // InvalidTransactionException on invalid promo or wrong category promo
        assertThrows(InvalidTransactionException.class, () -> poor.buyVehicle(gas, "INVALID"));
        assertThrows(InvalidTransactionException.class, () -> poor.buyVehicle(gas, "GREENEV"));

        // Duplicate VIP daily reward claim throws InvalidTransactionException
        poor.claimDailyReward();
        assertThrows(InvalidTransactionException.class, poor::claimDailyReward);
    }

    @Test
    void overloadedServiceAndTradeInAndDealerAdminWork() throws Exception {
        Customer silver = CustomerFactory.createCustomer("2", "Mustofa", 2_500_000_000.0);
        Vehicle car = new GasCar("Toyota", "GR Yaris", 850_000_000.0, 1, "Red", 1600, "6-Speed MT");

        // Buy via 1-arg overload
        silver.buyVehicle(car);
        assertEquals(0, car.getStock());

        // Service via 1-arg and 2-arg overloads
        Transaction s1 = silver.serviceVehicle(car);
        Transaction s2 = silver.serviceVehicle(car, ServicePackage.PREMIUM);
        assertEquals(2_500_000.0, s1.getAmount(), 0.01);
        assertEquals(3_750_000.0, s2.getAmount(), 0.01);

        // Trade-in restores resale value and empties garage
        double balanceBeforeSell = silver.getBankBalance();
        Transaction sold = silver.tradeInVehicle(0);
        assertEquals(0, silver.getGarage().size());
        assertEquals(balanceBeforeSell + sold.getAmount(), silver.getBankBalance(), 0.01);

        // DealerAdmin (second subclass of User) restocks the car
        DealerAdmin admin = CustomerFactory.createAdmin("ADM-1", "Admin PENS", "Operations");
        assertEquals("Dealer Admin", admin.getRoleLabel());
        admin.restockVehicle(car, 4);
        assertEquals(4, car.getStock());
    }
}
