package com.anhtester.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.testng.Assert;

/**
 * Màn hình Dashboard (Home) - màn hình đầu tiên khi mở app.
 */
public class DashboardPage extends BasePage {

   private final By menuButton = resourceId("header-menu");
   private final By signInCard = resourceId("home-sign-in");
   private final By usersTitle = text("Users");
   private final By booksTitle = text("Books");
   private final By categoriesTitle = text("Categories");
   private final By promotionsTitle = text("Promotions");

   @Step("Verify Dashboard hiển thị")
   public DashboardPage verifyDashboardDisplayed() {
      verifyDisplayed(menuButton, "Không thấy nút Menu trên header.");
      verifyDisplayed(accountMenuButton, "Không thấy nút Account menu.");
      verifyDisplayed(usersTitle, "Không thấy thống kê Users.");
      verifyDisplayed(booksTitle, "Không thấy thống kê Books.");
      verifyDisplayed(categoriesTitle, "Không thấy thống kê Categories.");
      verifyDisplayed(promotionsTitle, "Không thấy thống kê Promotions.");
      verifyDisplayed(bottomNavDashboard, "Không thấy bottom navigation.");
      return this;
   }

   @Step("Verify đã đăng nhập với tên: {0}")
   public DashboardPage verifyWelcomeUser(String name) {
      By welcome = text("Welcome " + name);
      verifyDisplayed(welcome, "Không thấy lời chào 'Welcome " + name + "' sau khi đăng nhập.");
      Assert.assertFalse(isDisplayed(signInCard, 2), "Card 'Book management sign in' vẫn hiển thị dù đã đăng nhập.");
      return this;
   }

   /**
    * Mở màn hình Sign in. Nếu app đang đăng nhập sẵn (noReset = true giữ phiên cũ) thì logout trước.
    */
   @Step("Mở màn hình Sign in")
   public SignInPage openSignIn() {
      if (isDisplayed(signInCard, DEFAULT_TIMEOUT)) {
         click(signInCard);
         return new SignInPage();
      }
      // Đang đăng nhập sẵn -> logout sẽ đưa về màn hình Sign in
      return logout();
   }

   @Step("Mở màn hình Register")
   public RegisterPage openRegister() {
      return openSignIn().openRegister();
   }
}
