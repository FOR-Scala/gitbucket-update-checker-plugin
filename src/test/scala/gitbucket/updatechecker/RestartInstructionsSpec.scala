package gitbucket.updatechecker

import gitbucket.updatechecker.service.RestartInstructions
import org.scalatest.funsuite.AnyFunSuite

class RestartInstructionsSpec extends AnyFunSuite {

  test("macOS uses launchd") {
    assert(RestartInstructions.forOs("Mac OS X").exists(_.command.contains("launchctl")))
  }

  test("Linux uses systemd and sysvinit") {
    val platforms = RestartInstructions.forOs("Linux").map(_.platform)
    assert(platforms.contains("systemd"))
    assert(platforms.contains("sysvinit"))
  }

  test("Windows uses the service command") {
    assert(RestartInstructions.forOs("Windows 10").exists(_.command.startsWith("sc ")))
  }

  test("Docker is suggested everywhere") {
    Seq("Linux", "Mac OS X", "Windows 10").foreach { os =>
      assert(RestartInstructions.forOs(os).exists(_.platform == "Docker"), os)
    }
  }
}
