package gitbucket.updatechecker

import gitbucket.updatechecker.util.VersionUtil
import org.scalatest.funsuite.AnyFunSuite

class VersionUtilSpec extends AnyFunSuite {

  test("clean strips a leading v and normalises underscores") {
    assert(VersionUtil.clean("v1.2.3") == "1.2.3")
    assert(VersionUtil.clean(" V1_2_3 ") == "1.2.3")
  }

  test("isNewer compares semantic versions") {
    assert(VersionUtil.isNewer("4.48.0", "4.47.2"))
    assert(VersionUtil.isNewer("1.10.0", "1.9.0"))
    assert(!VersionUtil.isNewer("1.0.0", "1.0.0"))
    assert(!VersionUtil.isNewer("4.47.0", "4.48.0"))
  }

  test("isNewer treats a release as newer than its snapshot") {
    assert(VersionUtil.isNewer("0.1.0", "0.1.0-SNAPSHOT"))
  }

  test("compare falls back to natural ordering for non-semver tags") {
    assert(VersionUtil.compare("release-10", "release-9") > 0)
    assert(VersionUtil.compare("release-9", "release-10") < 0)
  }

  test("pickLatest picks the highest version") {
    assert(VersionUtil.pickLatest(Seq("1.0.0", "v1.10.0", "1.9.0")) == Some("v1.10.0"))
    assert(VersionUtil.pickLatest(Nil).isEmpty)
  }
}
