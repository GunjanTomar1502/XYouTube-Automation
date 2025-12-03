package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */

    //method to open link and wait to load
    public void openLinkandWait(WebDriver driver, String url){
        driver.get(url);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(WebDriver -> ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete"));
    }

    //method to select tab to view
    public void topicToView(WebDriver driver, String topic){
        WebElement tab = driver.findElement(By.xpath("//div[@id='items']//child::ytd-guide-entry-renderer//a[@title='"+topic+"']"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(tab));
        tab.click();
    }

    //method for clicking on right arrow
    public void rightArrowClick(WebDriver driver, String contentPart){
        WebElement arrow = driver.findElement(By.xpath("//span[text()='"+contentPart+"']/ancestor::div[@id='dismissible']//div[@id='right-arrow']//button"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(arrow));
        while(arrow.isDisplayed()){
            arrow.click();
        }
    }

    //method to scroll sidebar of youtube
    public void scrollSidebar(WebDriver driver){
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebElement sidebar = driver.findElement(By.id("guide-inner-content"));
        WebDriverWait wait = new WebDriverWait(driver,Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(sidebar));
        js.executeScript("arguments[0].scrollTop = arguments[0].scrollHeight;", sidebar);
    }

    //method to click 'show more' in explore
    public void clickShowMore(WebDriver driver){
        WebElement showMore = driver.findElement(By.xpath("(//ytd-guide-section-renderer//div[@id='items'])[3]//ytd-guide-collapsible-entry-renderer"));
        showMore.click();
    }

    //method to retrieve details of movie
    public List<String> getMovieDetails(WebDriver driver){
        WebElement lastMovie = driver.findElement(By.xpath("//span[text()='Top selling']/ancestor::div[@id='dismissible']//ytd-grid-movie-renderer[last()]"));
        String movieGenre = lastMovie.findElement(By.xpath("./a//span[contains(@class,'grid-movie-renderer-metadata')]")).getText();
        String movieBadge = lastMovie.findElement(By.xpath("./ytd-badge-supported-renderer/div[2]/badge-shape")).getText();
        if(!movieGenre.isEmpty()){
            movieGenre = movieGenre.split("\\s")[0]; 
        }
        System.out.println(movieGenre);
        System.out.println(movieBadge);
        return Arrays.asList(movieGenre,movieBadge);
    }

    //method to retrieve song details
    public int getMusicDetails(WebDriver driver){
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollTo(0, 500)");
        WebDriverWait wait = new WebDriverWait(driver,Duration.ofSeconds(10));
        WebElement lastAlbum = driver.findElement(By.xpath("(//ytd-rich-grid-renderer[contains(@class,'ytd-two-column-browse-results-renderer')])[2]//ytd-rich-section-renderer[1]//ytd-rich-item-renderer[not(@hidden)][last()]"));
        wait.until(ExpectedConditions.visibilityOf(lastAlbum));
        String playlistTitle = lastAlbum.findElement(By.xpath(".//a[contains(@href,'playlist')]//span[@role]")).getText();
        System.out.println(playlistTitle);
        String musicCount = lastAlbum.findElement(By.xpath(".//div[@class='yt-badge-shape__text']")).getText();
        int music = Integer.parseInt(musicCount.replaceAll("[^0-9]", ""));
        return music;
    }

    //method to convert votes in numeric value 
    public long convertToNumericValue(String value){
        value = value.trim().toUpperCase();
        if(value.length()<=0) return 0;
        char lastChar = value.charAt(value.length()-1);
        int multiplier = 1;
        switch(lastChar){
            case 'K':
                multiplier = 1000;
                break;
            case 'M':
                multiplier = 1000000;
                break;
            case 'B':
                multiplier = 1000000000;
                break;
            default:
                if(Character.isDigit(lastChar)){
                    return Long.parseLong(value);
                } throw new IllegalArgumentException("Invalid Format: "+value);
        }
        String numericPart = value.substring(0, value.length()-1);
        double number = Double.parseDouble(numericPart);
        return (long) (number*multiplier);
    }

}
