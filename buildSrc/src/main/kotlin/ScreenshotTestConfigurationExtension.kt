import com.android.build.api.dsl.LibraryExtension
import com.android.build.gradle.internal.dsl.BaseAppModuleExtension
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure

fun Project.setupScreenshotTests() {
    val androidExt = extensions.findByType(LibraryExtension::class.java)
        ?: extensions.findByType(BaseAppModuleExtension::class.java)
    androidExt?.testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
    extensions.configure<RoborazziExtension> {
        outputDir = layout.projectDirectory.dir("src/test/screenshots")
    }
}
