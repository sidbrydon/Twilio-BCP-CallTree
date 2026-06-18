import React, { FC } from 'react';
import PeopleAltIcon from '@material-ui/icons/PeopleAlt';

import StatCard from './StatCard';

interface Props {
    value?: number;
}

const ContactsCard: FC<Props> = ({ value }) => (
    <StatCard
        value={value}
        title="Total Contacts"
        icon={PeopleAltIcon}
        bgColor="#ff9800"
        marginLeft="1em"
        marginRight="1em"
    />
);

export default ContactsCard;
