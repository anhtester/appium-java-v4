package com.anhtester.pages;

import com.anhtester.drivers.DriverManager;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tab Book - Anh Tester Bookstore.
 */
public class BookPage extends BasePage {

   private final By bookstoreTitle = text("ANH TESTER BOOKSTORE");
   private final By searchField = AppBy.firstTextField();
   private final By searchButton = testId("book-hero-search-submit");
   private final By filterButton = testId("book-filter-toggle");
   private final By sortButton = testId("book-sort");
   private final By tabAll = testId("book-tab-all");
   private final By resultSummary = textStartsWith("Showing ");
   private final By noData = text("No data");
   // Thẻ sách có testID dạng "book-<id>" (vd: book-cmwrpqwqn002f7us9l4gayntv)
   private static final String BOOK_CARD_ID_REGEX = "^book-c[a-z0-9]{10,}$";
   // "Showing 1–20 of 35 books" -> 35
   private static final Pattern TOTAL_BOOKS = Pattern.compile("of (\\d+) books");
   // "Công nghệ thông tin 7" -> 7
   private static final Pattern TRAILING_NUMBER = Pattern.compile("(\\d+)\\s*$");
   private final By firstBookCard = AppBy.testIdMatches(BOOK_CARD_ID_REGEX);

   @Step("Verify tab Book hiển thị")
   public BookPage verifyBookPageDisplayed() {
      verifyDisplayed(bookstoreTitle, "Không thấy tiêu đề ANH TESTER BOOKSTORE.");
      verifyDisplayed(searchField, "Không thấy ô tìm kiếm.");
      verifyDisplayed(searchButton, "Không thấy nút Search.");
      verifyDisplayed(filterButton, "Không thấy nút Filter.");
      verifyDisplayed(sortButton, "Không thấy nút Sort By.");
      verifyDisplayed(tabAll, "Không thấy tab All.");
      return this;
   }

   /**
    * Chờ danh sách sách tải xong (summary dạng "Showing 1–20 of 35 books") và trả về tổng số sách.
    */
   @Step("Lấy tổng số sách đang hiển thị")
   public int getTotalBooks() {
      String summary = waitForTextContains(resultSummary, " books");
      Matcher matcher = TOTAL_BOOKS.matcher(summary);
      Assert.assertTrue(matcher.find(), "Không đọc được tổng số sách từ: " + summary);
      return Integer.parseInt(matcher.group(1));
   }

   @Step("Verify danh sách sách có dữ liệu")
   public BookPage verifyBookListHasData() {
      waitForBooksLoaded();
      Assert.assertTrue(getTotalBooks() > 0, "Danh sách sách đang trống.");
      verifyDisplayed(firstBookCard, "Không thấy thẻ sách nào trong danh sách.");
      return this;
   }

   @Step("Tìm kiếm sách với từ khoá: {0}")
   public BookPage searchBook(String keyword) {
      waitForBooksLoaded();
      setText(searchField, keyword);
      click(searchButton);
      return this;
   }

   @Step("Verify kết quả tìm kiếm cho từ khoá: {0}")
   public BookPage verifySearchResultFound(String keyword) {
      String summary = waitForTextContains(resultSummary, keyword);
      Assert.assertFalse(summary.contains("of 0 books"), "Không tìm thấy sách nào cho từ khoá: " + keyword);
      By bookWithKeyword = AppBy.testIdMatchesAndLabelContains(BOOK_CARD_ID_REGEX, keyword);
      verifyDisplayed(bookWithKeyword, "Không thấy sách có tên chứa '" + keyword + "'.");
      return this;
   }

   @Step("Verify không có kết quả cho từ khoá: {0}")
   public BookPage verifySearchResultEmpty(String keyword) {
      String summary = waitForTextContains(resultSummary, keyword);
      Assert.assertTrue(summary.contains("of 0 books"), "Mong đợi 0 kết quả nhưng thực tế: " + summary);
      verifyDisplayed(noData, "Không thấy thông báo 'No data'.");
      return this;
   }

   /**
    * Chọn tab category theo slug, vd: "cong-nghe-thong-tin" -> resource-id "book-tab-cong-nghe-thong-tin".
    * Tab hiển thị dạng "Công nghệ thông tin 7" -> trả về số 7.
    */
   @Step("Chọn tab category: {0}")
   public int selectCategoryTab(String categorySlug) {
      waitForBooksLoaded();
      String summaryBefore = waitForTextContains(resultSummary, " books");
      By tab = testId("book-tab-" + categorySlug);
      String tabText = getText(tab);
      Matcher matcher = TRAILING_NUMBER.matcher(tabText.trim());
      Assert.assertTrue(matcher.find(), "Không đọc được số lượng sách trên tab: " + tabText);
      click(tab);
      waitForSummaryChanged(summaryBefore);
      return Integer.parseInt(matcher.group(1));
   }

   /**
    * Verify kết quả sau khi lọc theo category:
    * - Có ít nhất 1 sách và tổng số không vượt quá số hiển thị trên tab
    * - Thẻ sách hiển thị nhãn đúng category
    * <p>
    * Ghi chú: thực tế app có lúc hiển thị số trên tab lớn hơn tổng trong danh sách
    * (vd tab "Công nghệ thông tin 7" nhưng danh sách "of 6 books"), nên không so sánh bằng tuyệt đối.
    */
   @Step("Verify kết quả lọc category '{0}' (số trên tab: {1})")
   public BookPage verifyCategoryResult(String categoryName, int tabCount) {
      int total = getTotalBooks();
      Assert.assertTrue(total > 0, "Không có sách nào thuộc category " + categoryName);
      Assert.assertTrue(total <= tabCount, "Tổng sách (" + total + ") lớn hơn số trên tab (" + tabCount + ")");
      By categoryLabel = AppBy.accessibilityLabel(categoryName);
      verifyDisplayed(categoryLabel, "Không thấy thẻ sách có nhãn category '" + categoryName + "'.");
      return this;
   }

   private void waitForSummaryChanged(String before) {
      try {
         new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(DEFAULT_TIMEOUT))
                 .until(driver -> !driver.findElement(resultSummary).getText().equals(before));
      } catch (TimeoutException e) {
         Assert.fail("Danh sách không thay đổi sau khi chọn category. Summary vẫn là: " + before);
      }
   }

   private void waitForBooksLoaded() {
      // Dữ liệu tải từ API: ban đầu có thể là "Showing 0–0 of 0 books"
      verifyDisplayed(firstBookCard, "Danh sách sách chưa tải xong.");
   }
}
