package gitbucket.updatechecker

import gitbucket.updatechecker.model.{CheckStatus, UpdateResult}
import org.scalatest.funsuite.AnyFunSuite

class CheckStatusSpec extends AnyFunSuite {

  private def result(latest: Option[String], error: Option[String] = None) =
    UpdateResult("x", "1.0.0", latest, latest.map(_ => "url"), None, Some(0L), error)

  test("no result means never checked") {
    assert(CheckStatus.of(None, "1.0.0") == CheckStatus.NeverChecked)
  }

  test("an error wins over the version") {
    assert(CheckStatus.of(Some(result(Some("2.0.0"), Some("boom"))), "1.0.0") == CheckStatus.Failed("boom"))
  }

  test("a newer latest version means an update is available") {
    assert(CheckStatus.of(Some(result(Some("1.1.0"))), "1.0.0") == CheckStatus.UpdateAvailable("1.1.0"))
  }

  test("the same version means up to date") {
    assert(CheckStatus.of(Some(result(Some("1.0.0"))), "1.0.0") == CheckStatus.UpToDate)
  }

  test("no latest and no error means the source is unknown") {
    assert(CheckStatus.of(Some(result(None)), "1.0.0") == CheckStatus.SourceUnknown)
  }
}
