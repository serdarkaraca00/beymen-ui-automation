package com.testinium.beymen.tests;

import com.testinium.beymen.core.BaseTest;
import com.testinium.beymen.core.DriverFactory;
import com.testinium.beymen.pages.*;
import com.testinium.beymen.utils.ExcelReader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class BeymenEndToEndTest extends BaseTest {

    @Test
    void endToEnd_caseStudy() {
        // 1) Siteyi aç, çerez/popup kapat, ana sayfa kontrolü
        HomePage home = new HomePage(DriverFactory.get())
                .open()
                .acceptCookiesIfPresent()
                .closeGenderPopupIfPresent();
        Assertions.assertTrue(home.isLoaded(), "Ana sayfa başlığı 'Beymen' içermiyor!");

        // 2) Excel A1 -> "şort" yaz, sonra temizle
        String shortText = ExcelReader.readCell("data/searchData.xlsx", 0, 0); // A1
        home.typeInSearch(shortText)
                .clearSearch();

        // 3) Excel B1 -> "gömlek" yaz & ENTER
        String query = ExcelReader.readCell("data/searchData.xlsx", 0, 1); // B1
        home.typeInSearch(query)
                .pressEnterInSearch();

        // 4) URL arama parametresi doğrulaması
        new WebDriverWait(DriverFactory.get(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/search?q="));
        String decoded = URLDecoder.decode(DriverFactory.get().getCurrentUrl(), StandardCharsets.UTF_8);
        Assertions.assertTrue(decoded.toLowerCase().contains("/search?q=" + query.toLowerCase()),
                "URL beklenen arama parametresini içermiyor: " + decoded);


        //5) İlk ürüne tıklar.
        SearchResultsPage results = new SearchResultsPage(DriverFactory.get());
        Assertions.assertTrue(results.isLoadedForQuery(query));
        ProductPage product = results.clickFirstProduct();

        // 6) Ürün bilgisi + fiyatı TXT'ye yaz
        product.writeInfoToTxt();

        // Ürün sayfasındaki fiyatı al
        double productPrice = product.getPriceAsNumber();

        // Sepete eklemeden ÖNCE beden seç
        String pickedSize = product.chooseRandomAvailableSize();

        // Sepete ekle
        product.addToCart();
        CartPage cart = product.goToCart();

        // Sepet fiyatını oku ve karşılaştır
        double cartPrice = cart.getUnitPrice();
        Assertions.assertEquals(productPrice, cartPrice, 0.01,
                "Sepetteki birim fiyat ürün sayfasındaki fiyatla eşleşmiyor!");

        //Sepette ürün miktarı 2 olarak ayarlanır ve kontrol edilir.
        cart.setQuantityTo(2);
        Assertions.assertTrue(cart.isQuantity(2), "Ürün adedi 2 değil!");

        // Ürünü sil ve sepetin boş olduğunu doğrula
        cart.removeItem();
        Assertions.assertTrue(cart.isEmpty(), "Sepet boş değil!");

    }
}
