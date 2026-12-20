package gitbucket.updatechecker.service

/** Platform commands shown when a new GitBucket version is available. */
object RestartInstructions {

  /** One restart command for a platform.
    *
    * @param platform
    *   the platform or service manager
    * @param command
    *   the command to run after replacing the war
    */
  case class Instruction(platform: String, command: String)

  private val Docker =
    Instruction("Docker", "docker pull gitbucket/gitbucket && docker restart <container>")

  /** The instructions for a `os.name` value, e.g. `Linux` or `Mac OS X`. */
  def forOs(osName: String): Seq[Instruction] = {
    val os = osName.toLowerCase
    if (os.contains("mac") || os.contains("darwin")) {
      Seq(
        Instruction(
          "launchd (user)",
          "launchctl unload ~/Library/LaunchAgents/gitbucket.plist && launchctl load ~/Library/LaunchAgents/gitbucket.plist"
        ),
        Instruction(
          "launchd (system)",
          "sudo launchctl unload /Library/LaunchAgents/gitbucket.plist && sudo launchctl load /Library/LaunchAgents/gitbucket.plist"
        ),
        Docker
      )
    } else if (os.contains("win")) {
      Seq(
        Instruction("Windows service", "sc stop gitbucket && sc start gitbucket"),
        Instruction("Tomcat", "<restart the Tomcat service that hosts gitbucket.war>"),
        Docker
      )
    } else {
      Seq(
        Instruction("systemd", "sudo systemctl restart gitbucket"),
        Instruction("sysvinit", "sudo service gitbucket restart"),
        Docker
      )
    }
  }
}
