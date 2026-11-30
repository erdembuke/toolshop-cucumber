package runners;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Entry point for Maven Surefire: runs every feature file under src/test/resources/features
 * with the Cucumber engine. Cucumber settings live in junit-platform.properties
 */

@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
public class TestRunner {
}
