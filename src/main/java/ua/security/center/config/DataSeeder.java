package ua.security.center.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ua.security.center.domain.entity.AppUser;
import ua.security.center.domain.entity.Checklist;
import ua.security.center.domain.entity.LearningModule;
import ua.security.center.domain.entity.Quiz;
import ua.security.center.domain.enums.AccessLevel;
import ua.security.center.domain.enums.UserRole;
import ua.security.center.domain.enums.VolunteerStatus;
import ua.security.center.repository.AppUserRepository;
import ua.security.center.repository.ChecklistRepository;
import ua.security.center.repository.LearningModuleRepository;
import ua.security.center.repository.QuizRepository;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final LearningModuleRepository moduleRepository;
    private final ChecklistRepository checklistRepository;
    private final QuizRepository quizRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedContent();
    }

    private void seedAdmin() {
        String adminEmail = "admin@local";
        if (!userRepository.existsByEmail(adminEmail)) {
            AppUser admin = AppUser.builder()
                    .email(adminEmail)
                    .passwordHash(passwordEncoder.encode("Admin123!"))
                    .fullName("Administrator")
                    .role(UserRole.ADMIN)
                    .volunteerStatus(VolunteerStatus.APPROVED)
                    .build();

            userRepository.save(admin);
            log.info("===========================================");
            log.info("DEV ADMIN ACCOUNT CREATED:");
            log.info("Email: admin@local");
            log.info("Password: Admin123!");
            log.info("THIS IS FOR DEVELOPMENT ONLY - CHANGE IN PRODUCTION");
            log.info("===========================================");
        } else {
            log.info("Admin account already exists");
        }
    }

    private void seedContent() {
        seedModules();
        seedChecklists();
        seedQuizzes();
    }

    private void seedModules() {
        if (!moduleRepository.existsByTitle("Вступ до інформаційної безпеки")) {
            moduleRepository.save(LearningModule.builder()
                    .title("Вступ до інформаційної безпеки")
                    .shortDescription("Основні поняття та принципи інформаційної безпеки")
                    .content("# Вступ до інформаційної безпеки\n\nІнформаційна безпека — це комплекс заходів, спрямованих на захист інформації від несанкціонованого доступу, використання, розкриття, руйнування, модифікації або знищення.\n\n## Ключові поняття (тріада CIA):\n\n1. **Конфіденційність (Confidentiality)** — захист інформації від несанкціонованого доступу. Тільки авторизовані особи повинні мати доступ до даних.\n2. **Цілісність (Integrity)** — гарантія того, що інформація не була змінена без дозволу. Дані мають бути точними та повними.\n3. **Доступність (Availability)** — забезпечення доступу до інформації у потрібний момент для авторизованих користувачів.\n\n## Основні загрози:\n\n- **Зловмисне програмне забезпечення (Malware)** — віруси, трояни, програми-вимагачі\n- **Соціальна інженерія** — маніпуляція людьми для отримання конфіденційної інформації\n- **Несанкціонований доступ** — проникнення до систем без дозволу\n- **Витік даних** — випадкове або навмисне розголошення чутливої інформації\n\n## Базові принципи захисту:\n\n- Мінімальні привілеї — надавайте лише необхідний рівень доступу\n- Ешелонований захист — використовуйте кілька рівнів безпеки\n- Регулярне оновлення — підтримуйте програмне забезпечення в актуальному стані\n\nЦей модуль доступний для всіх користувачів, які очікують на схвалення.")
                    .accessLevel(AccessLevel.INTRO_ONLY)
                    .build());
        }

        if (!moduleRepository.existsByTitle("Захист персональних даних")) {
            moduleRepository.save(LearningModule.builder()
                    .title("Захист персональних даних")
                    .shortDescription("Методи та практики захисту персональної інформації")
                    .content("# Захист персональних даних\n\n## Що таке персональні дані?\n\nПерсональні дані — це будь-яка інформація, яка стосується ідентифікованої або ідентифікованої фізичної особи: ім'я, адреса, телефон, email, IP-адреса, дані геолокації тощо.\n\n## Категорії персональних даних:\n\n- **Звичайні**: ім'я, адреса, контактні дані\n- **Чутливі**: медичні дані, фінансова інформація, біометрія\n- **Особливо чутливі**: расове походження, релігійні погляди, судимості\n\n## Методи захисту:\n\n1. **Шифрування** — перетворення даних у нечитабельний формат\n2. **Контроль доступу** — обмеження доступу до даних\n3. **Псевдонімізація** — заміна ідентифікаторів псевдонімами\n4. **Мінімізація даних** — збирайте лише необхідну інформацію\n5. **Аудит безпеки** — регулярна перевірка систем захисту\n\n## Права суб'єктів даних:\n\n- Право на доступ до своїх даних\n- Право на виправлення неточних даних\n- Право на видалення (\"право бути забутим\")\n- Право на обмеження обробки\n\nЦей модуль доступний лише для затверджених волонтерів.")
                    .accessLevel(AccessLevel.FULL)
                    .build());
        }

        if (!moduleRepository.existsByTitle("Безпека паролів та двофакторна автентифікація")) {
            moduleRepository.save(LearningModule.builder()
                    .title("Безпека паролів та двофакторна автентифікація")
                    .shortDescription("Створення надійних паролів та налаштування 2FA")
                    .content("# Безпека паролів та двофакторна автентифікація\n\n## Чому паролі такі важливі?\n\nПароль — перша лінія захисту вашого облікового запису. Слабкий пароль може бути зламаний за лічені секунди.\n\n## Правила надійного пароля:\n\n1. **Довжина** — мінімум 12 символів, ідеально 16+\n2. **Складність** — великі та малі літери, цифри, спеціальні символи\n3. **Унікальність** — різні паролі для кожного сервісу\n4. **Непередбачуваність** — уникайте особистих даних (дата народження, ім'я)\n\n## Приклади:\n- Слабкий: `password123`\n- Середній: `MyDog2023!`\n- Надійний: `Tr0ub4dor&3!kF9m`\n- Кращий: фраза-пароль `Кіт-Бігає-По-Даху-777!`\n\n## Менеджери паролів:\n\nВикористовуйте менеджери паролів (Bitwarden, 1Password, KeePass) для зберігання унікальних паролів для кожного сервісу.\n\n## Двофакторна автентифікація (2FA):\n\n2FA додає другий рівень захисту — навіть якщо пароль скомпрометовано, зловмисник не зможе увійти.\n\n**Типи 2FA (від найнадійнішого):**\n1. Апаратні ключі безпеки (YubiKey)\n2. Додатки-автентифікатори (Google Authenticator, Authy)\n3. SMS-коди (менш надійно — вразливі до SIM-своппінгу)\n\nЦей модуль доступний лише для затверджених волонтерів.")
                    .accessLevel(AccessLevel.FULL)
                    .build());
        }

        if (!moduleRepository.existsByTitle("Розпізнавання фішингу та соціальна інженерія")) {
            moduleRepository.save(LearningModule.builder()
                    .title("Розпізнавання фішингу та соціальна інженерія")
                    .shortDescription("Як розпізнати та протидіяти атакам соціальної інженерії")
                    .content("# Розпізнавання фішингу та соціальна інженерія\n\n## Що таке соціальна інженерія?\n\nСоціальна інженерія — це психологічне маніпулювання людьми з метою отримання конфіденційної інформації або спонукання до певних дій.\n\n## Типи атак:\n\n### Фішинг (Phishing)\nПідроблені листи, що виглядають як офіційна комунікація від банків, держорганів або відомих компаній.\n\n**Ознаки фішингу:**\n- Термінові вимоги та погрози\n- Підозрілі посилання (перевіряйте URL)\n- Граматичні помилки\n- Запити особистої інформації\n- Підозрілий відправник\n\n### Спір-фішинг (Spear Phishing)\nЦілеспрямована атака на конкретну особу з використанням особистої інформації.\n\n### Вішинг (Vishing)\nТелефонні шахрайства — зловмисник представляється працівником банку, поліції тощо.\n\n### Смішинг (Smishing)\nФішинг через SMS-повідомлення.\n\n## Як захиститися:\n\n1. Перевіряйте відправника та URL перед кліком\n2. Не відкривайте вкладення з невідомих джерел\n3. Телефонуйте в організацію напряму для підтвердження\n4. Використовуйте антифішинговий захист в браузері\n5. Повідомляйте про підозрілі листи\n\nЦей модуль доступний лише для затверджених волонтерів.")
                    .accessLevel(AccessLevel.FULL)
                    .build());
        }

        if (!moduleRepository.existsByTitle("Безпека корпоративних мереж та VPN")) {
            moduleRepository.save(LearningModule.builder()
                    .title("Безпека корпоративних мереж та VPN")
                    .shortDescription("Захист мережевої інфраструктури та безпечний віддалений доступ")
                    .content("# Безпека корпоративних мереж та VPN\n\n## Основи мережевої безпеки\n\nМережева безпека захищає корпоративну інфраструктуру від несанкціонованого доступу та кібератак.\n\n## Ключові компоненти:\n\n### Брандмауер (Firewall)\nФільтрує мережевий трафік за встановленими правилами. Блокує підозрілі з'єднання.\n\n### VPN (Virtual Private Network)\nСтворює зашифрований тунель для безпечної передачі даних через публічні мережі.\n\n**Коли використовувати VPN:**\n- Підключення до публічного Wi-Fi\n- Робота з дому або поза офісом\n- Доступ до корпоративних ресурсів\n\n### Сегментація мережі\nПоділ мережі на зони зменшує ризик поширення атаки.\n\n## Небезпеки публічних Wi-Fi мереж:\n\n1. **Атака \"людина посередині\"** — перехоплення трафіку\n2. **Підроблені точки доступу** — злочинці створюють Wi-Fi з довіреними назвами\n3. **Підслуховування** — моніторинг незашифрованого трафіку\n\n## Рекомендації:\n\n- Завжди використовуйте VPN у публічних мережах\n- Вимикайте автоматичне підключення до Wi-Fi\n- Перевіряйте HTTPS на відвідуваних сайтах\n- Вимикайте Bluetooth коли не використовуєте\n- Регулярно оновлюйте прошивку роутера\n\nЦей модуль доступний лише для затверджених волонтерів.")
                    .accessLevel(AccessLevel.FULL)
                    .build());
        }

        log.info("Learning modules seeded");
    }

    private void seedChecklists() {
        if (!checklistRepository.existsByTitle("Чек-лист базової безпеки")) {
            checklistRepository.save(Checklist.builder()
                    .title("Чек-лист базової безпеки")
                    .items(Arrays.asList(
                            "Використовуйте складні паролі (мінімум 12 символів)",
                            "Увімкніть двофакторну автентифікацію на всіх важливих акаунтах",
                            "Регулярно оновлюйте програмне забезпечення та операційну систему",
                            "Робіть резервні копії важливих даних (правило 3-2-1)",
                            "Будьте обережні з фішинговими листами — перевіряйте відправника",
                            "Використовуйте VPN у публічних Wi-Fi мережах",
                            "Встановіть антивірусне програмне забезпечення",
                            "Не відкривайте підозрілі вкладення та посилання"
                    ))
                    .build());
        }

        if (!checklistRepository.existsByTitle("Чек-лист безпеки паролів")) {
            checklistRepository.save(Checklist.builder()
                    .title("Чек-лист безпеки паролів")
                    .items(Arrays.asList(
                            "Кожен акаунт має унікальний пароль",
                            "Паролі містять мінімум 12 символів",
                            "Використовуються великі та малі літери, цифри та символи",
                            "Пароль не містить особистої інформації (ім'я, дата народження)",
                            "Встановлено та використовується менеджер паролів",
                            "Двофакторна автентифікація увімкнена на email та банківських акаунтах",
                            "Паролі не зберігаються у браузері без шифрування",
                            "Регулярна зміна паролів для критичних акаунтів (раз на 6 місяців)",
                            "Перевірено чи паролі не потрапили до відомих витоків (haveibeenpwned.com)"
                    ))
                    .build());
        }

        if (!checklistRepository.existsByTitle("Чек-лист захисту від фішингу")) {
            checklistRepository.save(Checklist.builder()
                    .title("Чек-лист захисту від фішингу")
                    .items(Arrays.asList(
                            "Перевіряю адресу відправника електронного листа",
                            "Не клікаю на посилання в підозрілих листах — вводжу адресу вручну",
                            "Перевіряю URL сайту перед введенням паролю (HTTPS та правильний домен)",
                            "Не відкриваю вкладення від невідомих відправників",
                            "Налаштований спам-фільтр на поштовому клієнті",
                            "Підозрілі листи повідомляються в IT-відділ або адміністраторам",
                            "Не передаю особисту інформацію по телефону без верифікації",
                            "Встановлено антифішинговий плагін у браузері",
                            "Колеги та рідні проінструктовані про фішингові атаки"
                    ))
                    .build());
        }

        if (!checklistRepository.existsByTitle("Чек-лист безпеки пристроїв")) {
            checklistRepository.save(Checklist.builder()
                    .title("Чек-лист безпеки пристроїв")
                    .items(Arrays.asList(
                            "Встановлено PIN-код або пароль на смартфоні та комп'ютері",
                            "Увімкнено шифрування диска (BitLocker для Windows, FileVault для Mac)",
                            "Автоматичне блокування екрану через 5 хвилин бездіяльності",
                            "Операційна система та програми оновлені до останніх версій",
                            "Встановлено антивірусне ПЗ з актуальними базами",
                            "Вимкнено автоматичне підключення до Wi-Fi мереж",
                            "Bluetooth вимикається коли не використовується",
                            "Регулярно перевіряються дозволи додатків на смартфоні",
                            "Увімкнено функцію віддаленого блокування/знищення даних",
                            "Резервна копія смартфону зберігається у зашифрованому вигляді"
                    ))
                    .build());
        }

        log.info("Checklists seeded");
    }

    private void seedQuizzes() {
        if (!quizRepository.existsByTitle("Базові знання з інформаційної безпеки")) {
            quizRepository.save(Quiz.builder()
                    .title("Базові знання з інформаційної безпеки")
                    .questions(Arrays.asList(
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке фішинг?")
                                    .options(Arrays.asList(
                                            "Спосіб ловлі риби",
                                            "Метод шахрайства через підробні повідомлення",
                                            "Тип комп'ютерного вірусу",
                                            "Техніка програмування"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що означає CIA в контексті інформаційної безпеки?")
                                    .options(Arrays.asList(
                                            "Центральне розвідувальне агентство",
                                            "Конфіденційність, Цілісність, Доступність",
                                            "Комп'ютерна Інтернет Архітектура",
                                            "Корпоративний Інтернет Доступ"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Скільки символів мінімально повинен містити надійний пароль?")
                                    .options(Arrays.asList("6", "8", "12", "16"))
                                    .correctOptionIndex(2)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке двофакторна автентифікація (2FA)?")
                                    .options(Arrays.asList(
                                            "Використання двох різних паролів",
                                            "Перевірка особи двома способами (пароль + код)",
                                            "Подвійне шифрування даних",
                                            "Два різних облікових записи"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Яке правило резервного копіювання вважається найнадійнішим?")
                                    .options(Arrays.asList(
                                            "Правило 1-1-1: одна копія на одному носії",
                                            "Правило 2-1-0: дві копії, один носій",
                                            "Правило 3-2-1: три копії, два типи носіїв, одна поза межами",
                                            "Правило 4-2-2: чотири копії, два хмарних сховища"
                                    ))
                                    .correctOptionIndex(2)
                                    .build()
                    ))
                    .build());
        }

        if (!quizRepository.existsByTitle("Паролі та автентифікація")) {
            quizRepository.save(Quiz.builder()
                    .title("Паролі та автентифікація")
                    .questions(Arrays.asList(
                            Quiz.QuizQuestion.builder()
                                    .question("Який з наступних паролів є найнадійнішим?")
                                    .options(Arrays.asList(
                                            "password123",
                                            "Vasyl1990",
                                            "Tr0ub4dor&3!kF9",
                                            "QWERTY789"
                                    ))
                                    .correctOptionIndex(2)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке менеджер паролів?")
                                    .options(Arrays.asList(
                                            "Людина, що відповідає за паролі в організації",
                                            "Програма для безпечного зберігання та генерації паролів",
                                            "Файл Excel з усіма паролями",
                                            "Функція автозаповнення у браузері"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Який тип 2FA є найбезпечнішим?")
                                    .options(Arrays.asList(
                                            "SMS-коди на телефон",
                                            "Коди по email",
                                            "Апаратні ключі безпеки (YubiKey)",
                                            "Секретне запитання"
                                    ))
                                    .correctOptionIndex(2)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке SIM-своппінг?")
                                    .options(Arrays.asList(
                                            "Заміна SIM-карти на новий телефон",
                                            "Атака, при якій зловмисник переносить номер жертви на свою SIM",
                                            "Обмін телефонами між користувачами",
                                            "Подвоєння даних SIM-карти"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Як часто слід змінювати паролі від критичних акаунтів?")
                                    .options(Arrays.asList(
                                            "Щодня",
                                            "Щотижня",
                                            "Кожні 6-12 місяців або при підозрі на компрометацію",
                                            "Ніколи, якщо пароль надійний"
                                    ))
                                    .correctOptionIndex(2)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що означає «компрометація пароля»?")
                                    .options(Arrays.asList(
                                            "Пароль є занадто складним",
                                            "Пароль став відомим стороннім особам",
                                            "Пароль не відповідає вимогам складності",
                                            "Пароль занадто короткий"
                                    ))
                                    .correctOptionIndex(1)
                                    .build()
                    ))
                    .build());
        }

        if (!quizRepository.existsByTitle("Фішинг та соціальна інженерія")) {
            quizRepository.save(Quiz.builder()
                    .title("Фішинг та соціальна інженерія")
                    .questions(Arrays.asList(
                            Quiz.QuizQuestion.builder()
                                    .question("Яка ознака найчастіше вказує на фішинговий лист?")
                                    .options(Arrays.asList(
                                            "Лист надійшов у понеділок",
                                            "Лист написано українською мовою",
                                            "Термінові вимоги та погрози, підозрілий відправник",
                                            "Лист містить зображення"
                                    ))
                                    .correctOptionIndex(2)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке спір-фішинг (Spear Phishing)?")
                                    .options(Arrays.asList(
                                            "Масова розсилка фішингових листів",
                                            "Фішинг через SMS",
                                            "Цілеспрямована атака на конкретну особу з персональними деталями",
                                            "Фішинг через телефонні дзвінки"
                                    ))
                                    .correctOptionIndex(2)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Ви отримали дзвінок від «банку» з проханням назвати CVV карти. Ваші дії?")
                                    .options(Arrays.asList(
                                            "Надати CVV, адже банк має право питати",
                                            "Покласти слухавку і зателефонувати в банк за офіційним номером",
                                            "Назвати тільки перші 3 цифри",
                                            "Попросити почекати і перевірити сайт банку"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Як перевірити, чи є посилання в листі безпечним?")
                                    .options(Arrays.asList(
                                            "Клікнути і перевірити сайт",
                                            "Навести курсор на посилання та перевірити URL в нижній частині браузера",
                                            "Перевірити тільки довжину посилання",
                                            "Довіряти посиланню якщо лист виглядає офіційно"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке вішинг (Vishing)?")
                                    .options(Arrays.asList(
                                            "Фішинг через відеодзвінки",
                                            "Шахрайство через підроблені Wi-Fi мережі",
                                            "Телефонне шахрайство — зловмисник видає себе за довірену особу",
                                            "Фішинг через ігрові платформи"
                                    ))
                                    .correctOptionIndex(2)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Колега надіслав посилання на «важливий документ» через месенджер. Що робити?")
                                    .options(Arrays.asList(
                                            "Відразу відкрити — колезі можна довіряти",
                                            "Запитати колегу особисто або іншим каналом чи справді він надсилав",
                                            "Відкрити тільки якщо посилання коротке",
                                            "Переслати іншим колегам"
                                    ))
                                    .correctOptionIndex(1)
                                    .build()
                    ))
                    .build());
        }

        if (!quizRepository.existsByTitle("Безпека мереж та пристроїв")) {
            quizRepository.save(Quiz.builder()
                    .title("Безпека мереж та пристроїв")
                    .questions(Arrays.asList(
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке VPN і навіщо він потрібен?")
                                    .options(Arrays.asList(
                                            "Програма для прискорення інтернету",
                                            "Зашифрований тунель для безпечної передачі даних",
                                            "Альтернатива антивірусу",
                                            "Спосіб блокування реклами"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Яка небезпека існує при підключенні до публічного Wi-Fi?")
                                    .options(Arrays.asList(
                                            "Повільний інтернет",
                                            "Висока вартість з'єднання",
                                            "Перехоплення трафіку та атака «людина посередині»",
                                            "Пошкодження батареї пристрою"
                                    ))
                                    .correctOptionIndex(2)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що означає HTTPS на початку адреси сайту?")
                                    .options(Arrays.asList(
                                            "Сайт офіційний та безпечний на 100%",
                                            "З'єднання з сайтом зашифроване",
                                            "Сайт перевірений антивірусом",
                                            "Сайт не містить реклами"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке брандмауер (Firewall)?")
                                    .options(Arrays.asList(
                                            "Антивірусна програма",
                                            "Система захисту від пожеж у серверних",
                                            "Мережевий фільтр, що контролює вхідний та вихідний трафік",
                                            "Програма для резервного копіювання"
                                    ))
                                    .correctOptionIndex(2)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Навіщо шифрувати диск комп'ютера?")
                                    .options(Arrays.asList(
                                            "Щоб прискорити роботу комп'ютера",
                                            "Щоб захистити дані у разі фізичної крадіжки пристрою",
                                            "Щоб зменшити розмір файлів",
                                            "Щоб заблокувати доступ до інтернету"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Чому важливо регулярно оновлювати операційну систему?")
                                    .options(Arrays.asList(
                                            "Щоб отримати новий інтерфейс",
                                            "Щоб збільшити швидкість роботи",
                                            "Щоб виправити вразливості безпеки, які можуть використовувати хакери",
                                            "Оновлення не впливають на безпеку"
                                    ))
                                    .correctOptionIndex(2)
                                    .build()
                    ))
                    .build());
        }

        if (!quizRepository.existsByTitle("Конфіденційність та персональні дані")) {
            quizRepository.save(Quiz.builder()
                    .title("Конфіденційність та персональні дані")
                    .questions(Arrays.asList(
                            Quiz.QuizQuestion.builder()
                                    .question("Які дані вважаються персональними?")
                                    .options(Arrays.asList(
                                            "Тільки паспортні дані та ІПН",
                                            "Будь-яка інформація, що дозволяє ідентифікувати особу",
                                            "Тільки медичні та фінансові дані",
                                            "Лише ім'я та прізвище"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке «право бути забутим»?")
                                    .options(Arrays.asList(
                                            "Право видаляти некомфортні спогади",
                                            "Право вимагати видалення своїх персональних даних з систем",
                                            "Право на анонімність в інтернеті",
                                            "Право не відповідати на запити організацій"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що означає мінімізація даних у контексті захисту персональних даних?")
                                    .options(Arrays.asList(
                                            "Видалення всіх даних після використання",
                                            "Збір лише тих даних, які необхідні для конкретної мети",
                                            "Зменшення розміру файлів з даними",
                                            "Обмеження кількості користувачів системи"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке витік даних (Data Breach)?")
                                    .options(Arrays.asList(
                                            "Помилка при введенні даних",
                                            "Несанкціонований доступ або розкриття конфіденційної інформації",
                                            "Втрата флешки з даними",
                                            "Некоректне відображення даних на сайті"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Як перевірити чи ваші дані потрапили у витік?")
                                    .options(Arrays.asList(
                                            "Зателефонувати до поліції",
                                            "Перевірити сайт haveibeenpwned.com",
                                            "Спробувати увійти в акаунт з іншого пристрою",
                                            "Дані ніколи не витікають, якщо є пароль"
                                    ))
                                    .correctOptionIndex(1)
                                    .build(),
                            Quiz.QuizQuestion.builder()
                                    .question("Що таке псевдонімізація даних?")
                                    .options(Arrays.asList(
                                            "Зміна імені в документах",
                                            "Заміна прямих ідентифікаторів псевдонімами для захисту приватності",
                                            "Використання псевдоніму в соцмережах",
                                            "Шифрування всіх даних"
                                    ))
                                    .correctOptionIndex(1)
                                    .build()
                    ))
                    .build());
        }

        log.info("Quizzes seeded");
    }
}
