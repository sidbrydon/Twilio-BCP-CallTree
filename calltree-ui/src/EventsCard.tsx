import React, { FC } from 'react';
import EventIcon from '@material-ui/icons/Event';

import StatCard from './StatCard';

interface Props {
    value?: number;
}

const EventsCard: FC<Props> = ({ value }) => (
    <StatCard
        value={value}
        title="Total Active Events"
        icon={EventIcon}
        bgColor="#31708f"
        marginRight="1em"
    />
);

export default EventsCard;
