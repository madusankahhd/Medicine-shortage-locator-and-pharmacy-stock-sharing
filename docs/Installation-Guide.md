# Running the pharmacy project on Windows

Start in the repository folder containing `mvnw.cmd`, `pom.xml` and `frontend`. If you already cloned the project, skip the clone step.

```powershell
git clone https://github.com/isnas25/Medicine-shortage-locator-and-pharmacy-stock-sharing.git
Set-Location Medicine-shortage-locator-and-pharmacy-stock-sharing
```

## Check the environment

Use JDK 17, Node.js 24 with npm, and a local MongoDB server. The repository includes the Maven wrapper. The first build needs network access to download dependencies.

```powershell
java -version
javac -version
node -v
npm.cmd -v
Test-NetConnection 127.0.0.1 -Port 27017 -InformationLevel Quiet
```

The last command should return `True`. If it returns `False`, check `Get-Service MongoDB` if MongoDB was installed as a Windows service. Start a stopped service from an administrator terminal with `Start-Service MongoDB`. If Java is missing, check that the JDK bin directory is on PATH and reopen VS Code.

## Launch the application

Open four PowerShell terminals at the repository root. Keep each running. Wait for each backend to start before launching the next.

| Terminal | Component | Command |
| --- | --- | --- |
| 1 | Directory and catalogue | `.\mvnw.cmd spring-boot:run` |
| 2 | Stock | `.\mvnw.cmd -f pharmacy-stock-service/pom.xml spring-boot:run` |
| 3 | Locator | `.\mvnw.cmd -f shortage-locator-service/pom.xml spring-boot:run` |

In terminal 4, install the locked dependencies on first setup, then start Vite.

```powershell
Set-Location frontend
npm.cmd ci
npm.cmd run dev
```

Open the URL printed by Vite, normally [localhost:5173](http://localhost:5173). On subsequent starts, run `npm.cmd run dev` from the frontend folder. Using `npm.cmd` avoids the PowerShell script restriction on `npm.ps1`.

Use a local test account. A fresh database may have no registered users. Never commit passwords or personal records. Stop each process with Ctrl+C.

See [service dependencies](System-Architecture.md) and [verification steps](Testing-Documentation.md).
