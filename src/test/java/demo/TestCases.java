package demo;

import org.openqa.selenium.Keys;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.asserts.SoftAssert;
import org.testng.Assert;

import java.beans.Transient;
import java.time.Duration;
import java.util.List;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider { // Lets us read the data
        WebDriver driver = new ChromeDriver();
        Wrappers wrapper = new Wrappers();
        SoftAssert softassert = new SoftAssert();
        static long TEN_CRORE = 100000000;
        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */

        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */

        @Test
        public void testCase01() throws InterruptedException {
                System.out.println("Start Test Case: testCase01");
                wrapper.openLinkandWait(driver, "https://www.youtube.com");
                String currentUrl = driver.getCurrentUrl();
                Boolean status = false;
                status = currentUrl.contains("youtube");
                Assert.assertTrue(status, "The link doesn't contains youtube incorrect url.");
                wrapper.scrollSidebar(driver);
                WebElement aboutButton = driver.findElement(By.linkText("About"));
                aboutButton.click();
                WebElement messageContent = driver.findElement(By.className("ytabout__content"));
                String message = messageContent.getText();
                System.out.println(message);
                System.out.println("End Test Case: testCase01");
        }

        @Test
        public void testCase02() throws InterruptedException {
                System.out.println("Start Test Case: testCase02");
                wrapper.openLinkandWait(driver, "https://www.youtube.com");
                wrapper.topicToView(driver, "Movies");
                Thread.sleep(3000);
                wrapper.rightArrowClick(driver, "Top selling");
                List<String> movieDetails = wrapper.getMovieDetails(driver);
                String category = movieDetails.get(0);
                softassert.assertTrue(category.equals("Comedy") ||
                category.equals("Animation") || category.equals("Drama"));
                String badge = movieDetails.get(1).trim();
                softassert.assertTrue(badge.equals("A") || badge.equals("U/A 13+") || badge.equals("U/A"));
                softassert.assertAll();
                System.out.println("End Test Case: testCase02");
        }

        @Test
        public void testCase03() throws InterruptedException{
                System.out.println("Start Test Case: testCase03");
                wrapper.openLinkandWait(driver, "https://www.youtube.com");
                wrapper.topicToView(driver, "Music");
                Thread.sleep(5000);
                int songCount = wrapper.getMusicDetails(driver);
                softassert.assertTrue(songCount<=50);
                softassert.assertAll();
                System.out.println("End Test Case: testCase03");
        }

        @Test
        public void testCase04() throws InterruptedException {
                System.out.println("Start Test Case: testCase04");
                wrapper.openLinkandWait(driver, "https://www.youtube.com");
                wrapper.clickShowMore(driver);
                wrapper.topicToView(driver, "News");
                Thread.sleep(5000);
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
                List<WebElement> contentCards = driver.findElements(By.xpath("//span[text()='Latest news posts']/ancestor::div[@id='rich-shelf-header-container']/following-sibling::div[@id='contents-container']//ytd-post-renderer"));
                for (int i = 0; i < 3; i++) {
                        String title = contentCards.get(i).findElement(By.xpath(".//div[@id='header']//div[@id='author']")).getText();
                        System.out.println(title);
                        String body = contentCards.get(i).findElement(By.xpath(".//div[@id='body']//div[@id='post-text']//yt-formatted-string[@id='home-content-text']//span")).getText();
                        System.out.println(body);
                        String votes = contentCards.get(i).findElement(By.xpath(".//span[@id='vote-count-middle']")).getText();
                        System.out.println(wrapper.convertToNumericValue(votes));
                }
                System.out.println("End Test Case: testCase04");
        }

        @Test(dataProvider="excelData")
        public void testCase05(String searchWord){
                System.out.println("Start Test Case: testCase05");
                try{
                WebElement searchBar = driver.findElement(By.xpath("//input[@name='search_query']"));
                searchBar.clear(); 
                searchBar.sendKeys(searchWord);
                searchBar.sendKeys(Keys.ENTER);
                long totalViews = 0; //declare total views being 0 by default
                int totalVideo = 0;
                while(!(totalViews >= TEN_CRORE)) {
                        List<WebElement> views = driver.findElements(By.xpath("//ytd-video-renderer//ytd-video-meta-block//div[@id='metadata']//div[@id='metadata-line']//span[1]"));
                        // loop around list 
                        for(int i = totalVideo; i < views.size(); i++){
                                WebElement view = views.get(i);
                                String viewText = view.getText();
                                viewText = viewText.split(" ")[0];
                                totalViews += wrapper.convertToNumericValue(viewText);
                        }
                        JavascriptExecutor js = (JavascriptExecutor) driver;
                        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
                }} catch (Exception e){
                        System.out.println("Found exception");
                }
                System.out.println("End Test Case: testCase05");
        }

        @BeforeTest
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                // NOT NEEDED FOR SELENIUM MANAGER 
                // WebDriverManager.chromedriver().timeout(30).setup();

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);

                driver.manage().window().maximize();
        }

        @AfterTest
        public void endTest() {
                driver.close();
                driver.quit();

        }
}