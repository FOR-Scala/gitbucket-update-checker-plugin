package gitbucket.updatechecker

import gitbucket.updatechecker.service.LatestReleaseClient
import gitbucket.updatechecker.service.LatestReleaseClient.LatestVersion
import org.scalatest.funsuite.AnyFunSuite

class LatestReleaseClientSpec extends AnyFunSuite {

  test("tagFromLocation extracts the tag") {
    assert(LatestReleaseClient.tagFromLocation("https://github.com/owner/repo/releases/tag/v1.2.3") == Some("v1.2.3"))
    assert(
      LatestReleaseClient.tagFromLocation("https://github.com/owner/repo/releases/tag/4.48.0?x=1") == Some("4.48.0")
    )
  }

  test("tagFromLocation ignores pages that are not a release") {
    assert(LatestReleaseClient.tagFromLocation("https://github.com/owner/repo/releases").isEmpty)
    assert(LatestReleaseClient.tagFromLocation("https://github.com/owner/repo").isEmpty)
  }

  test("LatestVersion builds release and tag URLs") {
    assert(LatestVersion("v1", release = true).url("o", "r") == "https://github.com/o/r/releases/tag/v1")
    assert(LatestVersion("v1", release = false).url("o", "r") == "https://github.com/o/r/tree/v1")
  }
}
