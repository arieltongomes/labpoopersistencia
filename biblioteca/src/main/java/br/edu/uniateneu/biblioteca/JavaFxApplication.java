package br.edu.uniateneu.biblioteca;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import br.edu.uniateneu.biblioteca.view.TelaPrincipalView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;


public class JavaFxApplication extends Application {

	private ConfigurableApplicationContext springContext;

	@Override
	public void init() {
		springContext = new SpringApplicationBuilder(BibliotecaApplication.class)
				.headless(false)
				.run(getParameters().getRaw().toArray(String[]::new));
	}

	@Override
	public void start(Stage stage) {
		TelaPrincipalView telaPrincipal = springContext.getBean(TelaPrincipalView.class);
		telaPrincipal.mostrar(stage);
	}

	@Override
	public void stop() {
		springContext.close();
		Platform.exit();
	}
}
