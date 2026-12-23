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

package fr.paris.lutece.plugins.workflow.modules.formscarto.web;

import java.sql.Timestamp;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.forms.business.Form;
import fr.paris.lutece.plugins.forms.business.FormHome;
import fr.paris.lutece.plugins.workflow.modules.formscarto.business.EditFormsCartoUnitTree;
import fr.paris.lutece.plugins.workflow.modules.formscarto.business.EditFormsCartoUnitTreeHome;
import fr.paris.lutece.plugins.workflow.modules.formscarto.business.FormsCartoTaskConfig;
import fr.paris.lutece.plugins.workflow.modules.formscarto.service.FormsCartoTask;
import fr.paris.lutece.plugins.workflow.modules.formscarto.service.FormsCartoTaskService;
import fr.paris.lutece.plugins.workflowcore.service.config.ITaskConfigService;
import fr.paris.lutece.plugins.workflowcore.service.task.ITask;
import fr.paris.lutece.test.LuteceTestCase;
import fr.paris.lutece.test.mocks.MockHttpServletRequest;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Back office configuration of the task
 */
public class FormsCartoTaskComponentTest extends LuteceTestCase
{
    private static final int ID_TASK = 9201;
    private static final int ID_OTHER_TASK = 9202;

    @Inject
    private FormsCartoTaskComponent _component;
    @Inject
    @Named( FormsCartoTaskService.BEAN_NAME )
    private ITaskConfigService _taskConfigService;

    @Test
    public void testConfiguration( )
    {
        Form form = new Form( );
        form.setTitle( "form" );
        form.setDescription( "form" );
        form.setBreadcrumbName( "form" );
        form.setCreationDate( new Timestamp( System.currentTimeMillis( ) ) );
        form.setUpdateDate( new Timestamp( System.currentTimeMillis( ) ) );
        FormHome.create( form );
        ITask task = task( ID_TASK );
        ITask otherTask = task( ID_OTHER_TASK );

        assertNotNull( _component.getDisplayConfigForm( new MockHttpServletRequest( ), Locale.ENGLISH, task ) );

        save( task, "select_form_config", "form_select", String.valueOf( form.getId( ) ) );
        save( otherTask, "select_form_config", "form_select", String.valueOf( form.getId( ) ) );
        FormsCartoTaskConfig config = _taskConfigService.findByPrimaryKey( ID_TASK );
        assertEquals( form.getId( ), config.getForm( ).getId( ) );

        save( task, "select_affectation", "value_select_carto", "value", "layer_select_carto", "3", "layer_select_unittree", "unit" );
        save( task, "select_affectation", "value_select_carto", "value", "layer_select_carto", "", "layer_select_unittree", "unit" );
        List<EditFormsCartoUnitTree> listAssignments = EditFormsCartoUnitTreeHome.getEditFormsCartoUnitTreesListByIdConfig( ID_TASK );
        assertEquals( "an incomplete assignment is not saved", 1, listAssignments.size( ) );
        assertNotNull( _component.getDisplayConfigForm( new MockHttpServletRequest( ), Locale.ENGLISH, task ) );

        String strRemove = "delete_affectation_" + listAssignments.get( 0 ).getId( );
        save( otherTask, strRemove );
        assertEquals( "a task does not remove the assignment of another one", 1,
                EditFormsCartoUnitTreeHome.getEditFormsCartoUnitTreesListByIdConfig( ID_TASK ).size( ) );
        save( task, strRemove );
        assertTrue( EditFormsCartoUnitTreeHome.getEditFormsCartoUnitTreesListByIdConfig( ID_TASK ).isEmpty( ) );

        _taskConfigService.remove( ID_TASK );
        _taskConfigService.remove( ID_OTHER_TASK );
        FormHome.remove( form.getId( ) );
    }

    private ITask task( int nId )
    {
        ITask task = new FormsCartoTask( );
        task.setId( nId );
        return task;
    }

    private void save( ITask task, String strAction, String... parameters )
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.addParameter( "apply", strAction );
        for ( int i = 0; i < parameters.length; i += 2 )
        {
            request.addParameter( parameters [i], parameters [i + 1] );
        }
        assertNull( _component.doSaveConfig( request, Locale.ENGLISH, task ) );
    }
}
