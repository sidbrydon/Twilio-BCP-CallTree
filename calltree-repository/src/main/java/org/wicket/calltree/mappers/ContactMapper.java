package org.wicket.calltree.mappers;

import org.mapstruct.Mapper;
import org.wicket.calltree.dto.ContactDto;
import org.wicket.calltree.models.Contact;

@Mapper
public interface ContactMapper {
    ContactDto entityToDto(Contact contact);
    Contact dtoToEntity(ContactDto dto);

    /** @deprecated Use {@link #entityToDto(Contact)} instead. */
    @Deprecated
    default ContactDto contactToDto(Contact contact) {
        return entityToDto(contact);
    }

    /** @deprecated Use {@link #dtoToEntity(ContactDto)} instead. */
    @Deprecated
    default Contact dtoToContact(ContactDto dto) {
        return dtoToEntity(dto);
    }
}
