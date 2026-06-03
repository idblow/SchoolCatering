package ru.kr.schoolcatering;

import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import javafx.scene.control.TableView;
import org.testfx.framework.junit5.ApplicationTest;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginTest extends ApplicationTest {

    @Override
    public void start(Stage stage) throws Exception {
        new MainApplication().start(stage);
    }

    @Test
    @DisplayName("Позитивный тест 1: Успешная авторизация")
    void testSuccessfulLogin() {

        clickOn("#loginTF").write("admin");
        clickOn("#passwordTF").write("admin");
        clickOn("#loginButton");
        sleep(2000);

        boolean mainWindowOpened = lookup("#btnStudents").tryQuery().isPresent();
        assertThat(mainWindowOpened).isTrue();
    }
    @Test
    @DisplayName("Позитивный тест 2: Отображается таблица учеников")
    void testStudentsTableVisibleAfterLogin() {

        clickOn("#loginTF").write("admin");
        clickOn("#passwordTF").write("admin");
        clickOn("#loginButton");

        sleep(2000);

        clickOn("#btnStudents");
        sleep(500);

        boolean tableExists = lookup("#studentsTable").tryQuery().isPresent();
        assertThat(tableExists).isTrue();

        TableView<?> tableView = lookup("#studentsTable").query();
        assertThat(tableView.getItems()).isNotEmpty();
    }


    @Test
    @DisplayName("Негативный тест 1: Неверный логин показывает ошибку")
    void testInvalidLogin() {
        clickOn("#loginTF").write("wrong");
        clickOn("#passwordTF").write("wrong");
        clickOn("#loginButton");

        sleep(500);

        boolean errorVisible = lookup("#labelError").tryQuery().isPresent();
        assertThat(errorVisible).isTrue();
    }

    @Test
    @DisplayName("Негативный тест 2: Пустой логин показывает ошибку")
    void testEmptyLogin() {
        clickOn("#loginTF").write("");
        clickOn("#passwordTF").write("");
        clickOn("#loginButton");

        sleep(500);

        boolean errorVisible = lookup("#labelError").tryQuery().isPresent();
        assertThat(errorVisible).isTrue();
    }
}