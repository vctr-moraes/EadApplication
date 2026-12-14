# Diagrama de componentes

```mermaid
flowchart LR
    subgraph authuser["authuser service | porta 8087 | /ead-authuser"]
        direction TB
        AU_API["API REST<br/>AuthenticationController<br/>UserController<br/>UserCourseController"]
        AU_SERVICE["Serviços<br/>UserService<br/>UserCourseService"]
        AU_REPOSITORY["Repositórios JPA"]
        AU_DATABASE[("PostgreSQL<br/>ead-authuser")]
        AU_COURSE_CLIENT["CourseClient<br/>RestClient"]

        AU_API --> AU_SERVICE --> AU_REPOSITORY --> AU_DATABASE
        AU_API -->|"consulta de cursos do usuário"| AU_COURSE_CLIENT
    end

    subgraph course["course service | porta 8082 | /ead-course"]
        direction TB
        COURSE_API["API REST<br/>CourseController<br/>ModuleController<br/>LessonController<br/>CourseUserController"]
        COURSE_SERVICE["Serviços de cursos,<br/>módulos, aulas e matrículas"]
        COURSE_REPOSITORY["Repositórios JPA"]
        COURSE_DATABASE[("PostgreSQL<br/>ead-course")]
        COURSE_AUTHUSER_CLIENT["AuthUserClient<br/>RestClient"]

        COURSE_API --> COURSE_SERVICE --> COURSE_REPOSITORY --> COURSE_DATABASE
        COURSE_API -->|"consulta de usuários e validação de matrícula"| COURSE_AUTHUSER_CLIENT
        COURSE_SERVICE -->|"matrícula do usuário"| COURSE_AUTHUSER_CLIENT
    end

    AU_COURSE_CLIENT -->|"HTTP REST síncrono<br/>GET /courses?userId=..."| COURSE_API
    COURSE_AUTHUSER_CLIENT -->|"HTTP REST síncrono<br/>GET /users?courseId=...<br/>GET /users/{userId}<br/>POST /users/{userId}/courses/subscription"| AU_API

    classDef api fill:#dbeafe,stroke:#2563eb,color:#172554,stroke-width:2px
    classDef service fill:#dcfce7,stroke:#16a34a,color:#14532d,stroke-width:2px
    classDef repository fill:#fef3c7,stroke:#d97706,color:#78350f,stroke-width:2px
    classDef database fill:#ffedd5,stroke:#ea580c,color:#7c2d12,stroke-width:2px
    classDef client fill:#ede9fe,stroke:#7c3aed,color:#3b0764,stroke-width:2px
    classDef pending fill:#f1f5f9,stroke:#64748b,color:#334155,stroke-dasharray:5 5

    class AU_API,COURSE_API api
    class AU_SERVICE,COURSE_SERVICE service
    class AU_REPOSITORY,COURSE_REPOSITORY repository
    class AU_DATABASE,COURSE_DATABASE database
    class AU_COURSE_CLIENT,COURSE_AUTHUSER_CLIENT client
    class NOTIFICATION_APP,NOTIFICATION_WEB,PAYMENT_APP,PAYMENT_WEB pending
```
