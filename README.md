# Общий код для сервисов

## Описание
Общая реализация компонентов, используемых в нескольких сервисах.
Все подключается автоконфигурацией, сервису достаточно указать необходимые параметры и бины.

### Структура
| Пакет                            | Содержание                                                 |
|----------------------------------|------------------------------------------------------------|
| `ru.ifmo.se.common.datasource`   | Аннотации и аспект для работы с основной БД и ее репликами |
| `ru.ifmo.se.common.security`     | Аннотации и аспект для предоставления доступа по ролям     |
| `ru.ifmo.se.common.security.jwt` | Реализация выпуска и проверки JWT токенов                  |
| `ru.ifmo.se.common.person`       | Роли пользователя                                          |

### Мастер и реплики
Задаются два пула:

```yaml
spring:
  datasource:
    master:
      jdbc-url: jdbc:postgresql://db1:5432,db2:5432,db3:5432/app?targetServerType=primary
      username: app
      password: secret
    slave:
      jdbc-url: jdbc:postgresql://db1:5432,db2:5432,db3:5432/app?targetServerType=preferSecondary&loadBalanceHosts=true
      username: app
      password: secret
```

- По умолчанию запросы идут на мастер. 
- Методы и классы с `@ReadOnlyDataAccess` читают с реплики, поэтому
  аннотация подходит для чтений, которым не страшно отставание репликации.
- Если `slave` не задан, все идет на мастер.

### Токен и роли
Задается `security.jwt.secret` - общий для всех сервисов секрет, не короче 32 байт.

Токен берется из cookie `accessToken`.

Сервис реализует `AuthenticatedPersonLoader`, который по токену находит пользователя, и добавляет фильтр в цепочку:

```kotlin
@Component
class PersonAuthenticationLoader(
    private val personRepository: PersonRepository,
) : AuthenticatedPersonLoader {
    override fun load(token: AccessToken): AuthenticatedPerson? =
        personRepository.findById(PersonId(token.personId))?.let { AuthenticatedPerson(it, it.role) }
}

@Bean
fun filterChain(http: HttpSecurity, authenticationFilter: AuthenticationFilter): SecurityFilterChain =
    http
        .addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
        .build()
```

То, что вернул loader, становится principal запроса. Впоследствии роль берется из него.

```kotlin
@RequiresRole(PersonRole.HR, PersonRole.TEAM_LEAD)
@GetMapping("/{id}/recording")
fun getRecording()
```


## Подключение
### Опубликованная версия
В `build.gradle.kts` сервиса:
```kotlin
repositories {
    mavenCentral()
    maven("https://maven.pkg.github.com/itmorethan/common") {
        credentials {
            username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
            password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GPR_TOKEN")).orNull
        }
        content { includeGroup("ru.ifmo.se") }
    }
}

dependencies {
    implementation("ru.ifmo.se:common:0.1.0")
}
```

Для чтения из GitHub Packages нужен классический персональный токен с правом `read:packages`:

- локально в `~/.gradle/gradle.properties` указываются:
  - `gpr.user` - логин GitHub
  - `gpr.key` - токен
- в GitHub Actions токен хранится в секрете `PACKAGES_READ_TOKEN` и передается в переменную `GPR_TOKEN`:

  ```yaml
  - name: Build
    env:
      GPR_TOKEN: ${{ secrets.PACKAGES_READ_TOKEN }}
    run: ./gradlew build
  ```

### Локальная версия
Чтобы сервис собирался с локальными исходниками `common`, а не с опубликованной версией, в `settings.gradle.kts`
сервиса добавляется:

```kotlin
providers.gradleProperty("common.path").orNull?.let { includeBuild(it) }
```

Путь к копии `common` указывается в `~/.gradle/gradle.properties`:

```properties
common.path=/path/to/itmo-team-common
```

Либо разово можно с использованием флага:
```shell
./gradlew build -Pcommon.path=path/to/itmo-team-common
```

## Релиз
Версия задается в `gradle.properties`. 
При пуше в основную ветку workflow собирает пакет и ставит тег `v<version>`, если такого тега еще нет. 
Для нового релиза достаточно поднять `version`. 


## Команды
| Команда                         | Действие                           |
|---------------------------------|------------------------------------|
| `./gradlew build`               | сборка, линтер и тесты             |
| `./gradlew ktlintFormat`        | исправить стиль кода               |
| `./gradlew publishToMavenLocal` | установить в локальный репозиторий |
