package gitbucket.updatechecker

import gitbucket.updatechecker.model.MappingSource
import gitbucket.updatechecker.service.RepoMappings
import org.scalatest.funsuite.AnyFunSuite

class RepoMappingsSpec extends AnyFunSuite {

  private val bundled = Map(
    "monitoring" -> "yoshinorin/gitbucket-monitoring-plugin",
    "foo" -> "someone/gitbucket-foo-plugin"
  )

  test("jarPluginId extracts the id between gitbucket- and -plugin") {
    assert(RepoMappings.jarPluginId("gitbucket-monitoring-plugin-5.1.0.jar") == Some("monitoring"))
    assert(RepoMappings.jarPluginId("gitbucket-x-plugin_2.13-0.1.0.jar") == Some("x"))
    assert(RepoMappings.jarPluginId("something-else.jar").isEmpty)
  }

  test("resolve prefers an admin override") {
    val mapping = RepoMappings.resolve(
      "monitoring",
      "gitbucket-monitoring-plugin-5.1.0.jar",
      Map("monitoring" -> "me/fork"),
      bundled
    )
    assert(mapping.map(_.repository) == Some("me/fork"))
    assert(mapping.map(_.source) == Some(MappingSource.Override))
  }

  test("resolve uses the bundled list by plugin id") {
    val mapping = RepoMappings.resolve("monitoring", "gitbucket-monitoring-plugin-5.1.0.jar", Map.empty, bundled)
    assert(mapping.map(_.repository) == Some("yoshinorin/gitbucket-monitoring-plugin"))
    assert(mapping.map(_.source) == Some(MappingSource.Bundled))
  }

  test("resolve falls back to the jar name") {
    val mapping = RepoMappings.resolve("other-id", "gitbucket-foo-plugin-1.0.jar", Map.empty, bundled)
    assert(mapping.map(_.repository) == Some("someone/gitbucket-foo-plugin"))
    assert(mapping.map(_.source) == Some(MappingSource.Heuristic))
  }

  test("resolve returns None when nothing is known") {
    assert(RepoMappings.resolve("unknown", "custom.jar", Map.empty, bundled).isEmpty)
  }
}
