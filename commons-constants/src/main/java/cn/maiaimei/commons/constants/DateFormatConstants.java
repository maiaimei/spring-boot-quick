package cn.maiaimei.commons.constants;

public interface DateFormatConstants {

  String DATE = "yyyy-MM-dd";
  String DATE_WITHOUT_SEPARATOR = "yyyyMMdd";
  String DATE_WITH_SLASH = "yyyy/MM/dd";
  String DATE_WITH_DOT = "yyyy.MM.dd";
  String DATE_WITH_CHINESE = "yyyy年MM月dd日";

  String YEAR_MONTH = "yyyy-MM";
  String YEAR_MONTH_WITH_SLASH = "yyyy/MM";

  String MONTH_DAY = "MM-dd";
  String MONTH_DAY_WITH_SLASH = "MM/dd";

  String TIME_WITH_HOUR_MINUTE = "HH:mm";
  String TIME_ONLY = "HH:mm:ss";
  String TIME_WITH_MILLIS = "HH:mm:ss.SSS";
  String TIME_WITHOUT_SEPARATOR = "HHmmss";

  String DATE_TIME = "yyyy-MM-dd HH:mm:ss";
  String DATE_TIME_WITH_MILLIS = "yyyy-MM-dd HH:mm:ss.SSS";
  String DATE_TIME_WITHOUT_SEPARATOR = "yyyyMMddHHmmss";
  String DATE_TIME_WITH_MILLIS_WITHOUT_SEPARATOR = "yyyyMMddHHmmssSSS";

  String DATE_TIME_WITH_TZ_ISO8601 = "yyyy-MM-dd'T'HH:mm:ssXXX";
  String DATE_TIME_WITH_TZ = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX";

  String UTC_DATE_TIME = "yyyy-MM-dd'T'HH:mm:ss'Z'";
  String UTC_DATE_TIME_WITH_MILLIS = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"; // ISO 8601 标准下的 UTC 时间格式，常用于 API 接口、日志和跨时区系统之间的时间传输
  String UTC_DATE_TIME_WITH_OFFSET = "yyyy-MM-dd'T'HH:mm:ssXXX";
  String UTC_DATE_TIME_WITH_MILLIS_AND_OFFSET = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX";

}