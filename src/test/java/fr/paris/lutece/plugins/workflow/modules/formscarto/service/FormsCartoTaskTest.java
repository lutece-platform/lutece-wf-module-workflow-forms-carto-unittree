/*
 * Copyright (c) 2002-2025, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *"
 * License 1.0
 */

package fr.paris.lutece.plugins.workflow.modules.formscarto.service;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.workflow.modules.formscarto.business.FormsCartoTaskConfig;
import fr.paris.lutece.plugins.workflowcore.business.config.ITaskConfig;
import fr.paris.lutece.plugins.workflowcore.service.task.ITask;
import fr.paris.lutece.plugins.workflowcore.service.task.ITaskFactory;
import fr.paris.lutece.test.LuteceTestCase;
import jakarta.inject.Inject;

/**
 * Instantiation of the task and search of the zone that contains a position
 */
public class FormsCartoTaskTest extends LuteceTestCase
{
    private static final String TASK_KEY = "formsCartoTask";
    private static final String ZONE_1 = "{\"type\":\"Polygon\",\"coordinates\":[[[0,0],[0,10],[10,10],[10,0],[0,0]]]}";
    private static final String ZONE_2 = "{\"type\":\"Feature\",\"properties\":{},\"geometry\":{\"type\":\"Polygon\",\"coordinates\":[[[20,20],[20,30],[30,30],[30,20],[20,20]]]}}";

    @Inject
    private ITaskFactory _taskFactory;

    @Test
    public void testTaskFactory( )
    {
        ITask task = _taskFactory.newTask( TASK_KEY, java.util.Locale.ENGLISH );
        assertTrue( task instanceof FormsCartoTask );
        ITaskConfig config = _taskFactory.newTaskConfig( TASK_KEY );
        assertTrue( config instanceof FormsCartoTaskConfig );
        task.setId( 9301 );
        assertTrue( "a task without configuration does nothing", task.processTaskWithResult( 1, "TEST", 1, null, java.util.Locale.ENGLISH, null ) );
    }

    @Test
    public void testIsInOneOf( )
    {
        assertTrue( FormsCartoTask.isInOneOf( point( 5, 5 ), Arrays.asList( ZONE_1, ZONE_2 ) ) );
        assertTrue( FormsCartoTask.isInOneOf( point( 25, 25 ), Arrays.asList( ZONE_1, ZONE_2 ) ) );
        assertFalse( FormsCartoTask.isInOneOf( point( 15, 15 ), Arrays.asList( ZONE_1, ZONE_2 ) ) );
        assertFalse( FormsCartoTask.isInOneOf( point( 5, 5 ), Collections.emptyList( ) ) );
    }

    @Test
    public void testUnreadableGeometryIsIgnored( )
    {
        assertTrue( FormsCartoTask.isInOneOf( point( 5, 5 ), Arrays.asList( "not geojson", ZONE_1 ) ) );
        assertFalse( FormsCartoTask.isInOneOf( "coordinates", Arrays.asList( ZONE_1 ) ) );
    }

    private String point( int nX, int nY )
    {
        return "{\"type\":\"Feature\",\"properties\":{},\"geometry\":{\"type\":\"Point\",\"coordinates\":[" + nX + "," + nY + "]}}";
    }
}
