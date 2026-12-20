package gitbucket.updatechecker

import gitbucket.updatechecker.model.UpdateCheckerSetting
import org.scalatest.funsuite.AnyFunSuite

class UpdateCheckerSettingSpec extends AnyFunSuite {

  test("clampInterval defaults to one week") {
    assert(UpdateCheckerSetting.clampInterval(None) == UpdateCheckerSetting.DefaultIntervalHours)
  }

  test("clampInterval enforces a floor of one day") {
    assert(UpdateCheckerSetting.clampInterval(Some(2)) == UpdateCheckerSetting.MinIntervalHours)
    assert(UpdateCheckerSetting.clampInterval(Some(24)) == 24)
  }

  test("clampInterval keeps larger values") {
    assert(UpdateCheckerSetting.clampInterval(Some(72)) == 72)
  }

  test("clampInterval treats non-positive values as unset") {
    assert(UpdateCheckerSetting.clampInterval(Some(0)) == UpdateCheckerSetting.DefaultIntervalHours)
    assert(UpdateCheckerSetting.clampInterval(Some(-3)) == UpdateCheckerSetting.DefaultIntervalHours)
  }
}
