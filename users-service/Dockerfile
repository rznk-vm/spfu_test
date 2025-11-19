# Базовий образ Postgres
FROM postgres:15

# Встановлюємо локалі та українські словники
RUN apt-get update && apt-get install -y \
    locales \
    hunspell-uk \
 && sed -i '/uk_UA.UTF-8/s/^# //' /etc/locale.gen \
 && locale-gen

# Задаємо українську локаль як основну
ENV LANG=uk_UA.UTF-8
ENV LC_ALL=uk_UA.UTF-8

# Створюємо словникові файли для full-text search
RUN mkdir -p /usr/share/postgresql/15/tsearch_data \
 && cp /usr/share/hunspell/uk_UA.aff /usr/share/postgresql/15/tsearch_data/uk_UA.aff \
 && cp /usr/share/hunspell/uk_UA.dic /usr/share/postgresql/15/tsearch_data/uk_UA.dict \
 && printf '' > /usr/share/postgresql/15/tsearch_data/ukrainian.stop
