package ru.netology.bdd.steps;

import com.codeborne.selenide.Selenide;
import io.cucumber.java.After;
import io.cucumber.java.ru.И;
import io.cucumber.java.ru.Когда;
import io.cucumber.java.ru.Пусть;
import io.cucumber.java.ru.Тогда;
import ru.netology.bdd.data.DataHelper;
import ru.netology.bdd.page.DashboardPage;
import ru.netology.bdd.page.LoginPage;
import ru.netology.bdd.page.VerificationPage;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TemplateSteps {
    private static LoginPage loginPage;
    private static DashboardPage dashboardPage;
    private static VerificationPage verificationPage;

    @Пусть("открыта страница с формой авторизации {string}")
    public void openAuthPage(String url) {
        loginPage = Selenide.open(url, LoginPage.class);
    }

    @Когда("пользователь пытается авторизоваться с именем {string} и паролем {string}")
    public void loginWithNameAndPassword(String login, String password) {
        verificationPage = loginPage.validLogin(new DataHelper.AuthInfo(login, password));
    }

    @И("пользователь вводит корректный проверочный код из 'смс' {string}")
    public void setValidCode(String verificationCode) {
        dashboardPage = verificationPage.validVerify(new DataHelper.VerificationCode(verificationCode));
    }

    @Тогда("происходит успешная авторизация и пользователь попадает на страницу 'Личный кабинет'")
    public void verifyDashboardPage() {
        // Проверка видимости заголовка уже выполняется в конструкторе DashboardPage
    }

    @Пусть("пользователь залогинен с именем {string} и паролем {string}")
    public void loggedInWithNameAndPassword(String login, String password) {
        loginPage = Selenide.open("http://localhost:9999", LoginPage.class);
        var authInfo = new DataHelper.AuthInfo(login, password);
        verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = DataHelper.getVerificationCodeFor(authInfo);
        dashboardPage = verificationPage.validVerify(verificationCode);
    }

    @Когда("^пользователь переводит ([\\d\\s]+) рублей с карты с номером ([\\d\\s]+) на свою (\\d+) карту с главной страницы$")
    public void transferMoneyFromCardToCard(String amount, String cardNumberFrom, int cardIndexTo) {
        var cleanAmount = amount.replace(" ", "");
        var cardInfoFrom = new DataHelper.CardInfo(cardNumberFrom.trim(), "");
        var transferPage = dashboardPage.selectCardToTransferByIndex(cardIndexTo - 1);
        dashboardPage = transferPage.makeValidTransfer(cleanAmount, cardInfoFrom);
    }

    @Тогда("^баланс его (\\d+) карты из списка на главной странице должен стать ([\\d\\s]+) рублей$")
    public void verifyCardBalance(int cardIndex, String expectedBalance) {
        var cleanExpectedBalance = Integer.parseInt(expectedBalance.replace(" ", ""));
        var actualBalance = dashboardPage.getCardBalanceByIndex(cardIndex - 1);
        assertEquals(cleanExpectedBalance, actualBalance);
    }

    @After
    public void tearDown() {
        if (dashboardPage != null) {
            int currentFirstBalance = dashboardPage.getCardBalanceByIndex(0);
            int initialBalance = 10000;
            int diff = currentFirstBalance - initialBalance;

            if (diff > 0) {
                var transferPage = dashboardPage.selectCardToTransferByIndex(1);
                dashboardPage = transferPage.makeValidTransfer(String.valueOf(diff), DataHelper.getFirstCardInfo());
            } else if (diff < 0) {
                var transferPage = dashboardPage.selectCardToTransferByIndex(0);
                dashboardPage = transferPage.makeValidTransfer(String.valueOf(Math.abs(diff)), DataHelper.getSecondCardInfo());
            }
            dashboardPage = null;
        }
        Selenide.closeWebDriver();
    }
}