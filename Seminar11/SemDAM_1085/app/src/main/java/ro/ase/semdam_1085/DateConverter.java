package ro.ase.semdam_1085;
import androidx.room.TypeConverter;

import java.util.Date;
//NU PICA LA TEST!
public class DateConverter {
    @TypeConverter
    public Date fromTimeStamp(Long value)
    {
        return value==null ? null:new Date(value);
    }

    @TypeConverter
    public Long dateToTimeStamp(Date date)
    {
        if(date==null)
            return null;
        else
            return date.getTime(); // intoarce data curenta in format Long direct
    }

}
