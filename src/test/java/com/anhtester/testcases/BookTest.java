package com.anhtester.testcases;

import com.anhtester.common.BaseTest;
import com.anhtester.helpers.JsonHelpers;
import com.anhtester.pages.BookPage;
import com.anhtester.pages.DashboardPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic("Anh Tester Book App")
@Feature("Book")
public class BookTest extends BaseTest {

   @Test(priority = 1)
   @Story("UI")
   @Description("Mở tab Book từ bottom navigation, hiển thị tiêu đề, ô tìm kiếm, Filter, Sort và tab All")
   public void testBookPageDisplayed() {
      new DashboardPage()
              .openBookTab()
              .verifyBookPageDisplayed();
   }

   @Test(priority = 2)
   @Story("Book list")
   @Description("Danh sách sách có dữ liệu và hiển thị ít nhất một thẻ sách")
   public void testBookListHasData() {
      new DashboardPage()
              .openBookTab()
              .verifyBookListHasData();
   }

   @Test(priority = 3)
   @Story("Search")
   @Description("Tìm kiếm sách theo từ khoá (đọc từ test_data/data.json) trả về kết quả có tên chứa từ khoá")
   public void testSearchBookFound() {
      String keyword = JsonHelpers.getValueJsonObject("book", "search_found_keyword");
      new DashboardPage()
              .openBookTab()
              .searchBook(keyword)
              .verifySearchResultFound(keyword);
   }

   @Test(priority = 4)
   @Story("Search")
   @Description("Tìm kiếm với từ khoá không tồn tại (đọc từ data.json), hiển thị 0 kết quả và 'No data'")
   public void testSearchBookNotFound() {
      String keyword = JsonHelpers.getValueJsonObject("book", "search_not_found_keyword");
      new DashboardPage()
              .openBookTab()
              .searchBook(keyword)
              .verifySearchResultEmpty(keyword);
   }

   @Test(priority = 5)
   @Story("Category")
   @Description("Chọn tab category 'Công nghệ thông tin', danh sách chỉ hiển thị sách thuộc category đó")
   public void testFilterByCategoryCongNgheThongTin() {
      BookPage bookPage = new DashboardPage().openBookTab();
      int tabCount = bookPage.selectCategoryTab("cong-nghe-thong-tin");
      bookPage.verifyCategoryResult("Công nghệ thông tin", tabCount);
   }

   @Test(priority = 6)
   @Story("Category")
   @Description("Chọn tab category 'Khoa học', danh sách chỉ hiển thị sách thuộc category đó")
   public void testFilterByCategoryKhoaHoc() {
      BookPage bookPage = new DashboardPage().openBookTab();
      int tabCount = bookPage.selectCategoryTab("khoa-hoc");
      bookPage.verifyCategoryResult("Khoa học", tabCount);
   }

   @Test(priority = 7)
   @Story("Navigation")
   @Description("Từ tab Book quay lại Dashboard bằng bottom navigation")
   public void testNavigateBackToDashboard() {
      new DashboardPage()
              .openBookTab()
              .verifyBookPageDisplayed()
              .openDashboardTab()
              .verifyDashboardDisplayed();
   }
}
