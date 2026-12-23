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

package fr.paris.lutece.plugins.workflow.modules.formscarto.business;

import java.util.List;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.workflow.modules.formscarto.service.FormsCartoTaskService;
import fr.paris.lutece.plugins.workflowcore.service.config.ITaskConfigService;
import fr.paris.lutece.test.LuteceTestCase;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Storage of the configuration of the task and of its assignments
 */
public class FormsCartoTaskConfigBusinessTest extends LuteceTestCase
{
    private static final int ID_TASK = 9101;
    private static final int ID_OTHER_TASK = 9102;

    @Inject
    @Named( FormsCartoTaskService.BEAN_NAME )
    private ITaskConfigService _taskConfigService;

    @Test
    public void testConfigAndAssignments( )
    {
        create( ID_TASK );
        create( ID_OTHER_TASK );
        EditFormsCartoUnitTree assignment = EditFormsCartoUnitTreeHome.create( newAssignment( ID_TASK ) );
        EditFormsCartoUnitTreeHome.create( newAssignment( ID_OTHER_TASK ) );

        FormsCartoTaskConfig loaded = _taskConfigService.findByPrimaryKey( ID_TASK );
        assertNotNull( loaded );
        assertEquals( ID_TASK, loaded.getIdTask( ) );
        List<EditFormsCartoUnitTree> listAssignments = loaded.getListEditFormsCartoUnitTree( );
        assertEquals( 1, listAssignments.size( ) );
        assertEquals( "value", listAssignments.get( 0 ).getFieldValueForms( ) );
        assertEquals( "3", listAssignments.get( 0 ).getFieldCartoLayer( ) );
        assertEquals( "unit", listAssignments.get( 0 ).getFieldUnittree( ) );

        assignment.setFieldUnittree( "other_unit" );
        EditFormsCartoUnitTreeHome.update( assignment );
        assertEquals( "other_unit", EditFormsCartoUnitTreeHome.findByPrimaryKey( assignment.getId( ) ).get( ).getFieldUnittree( ) );

        _taskConfigService.remove( ID_TASK );
        assertNull( _taskConfigService.findByPrimaryKey( ID_TASK ) );
        assertTrue( EditFormsCartoUnitTreeHome.getEditFormsCartoUnitTreesListByIdConfig( ID_TASK ).isEmpty( ) );
        assertEquals( 1, EditFormsCartoUnitTreeHome.getEditFormsCartoUnitTreesListByIdConfig( ID_OTHER_TASK ).size( ) );

        _taskConfigService.remove( ID_OTHER_TASK );
    }

    private void create( int nIdTask )
    {
        FormsCartoTaskConfig config = new FormsCartoTaskConfig( );
        config.setIdTask( nIdTask );
        _taskConfigService.create( config );
    }

    private EditFormsCartoUnitTree newAssignment( int nIdTask )
    {
        EditFormsCartoUnitTree assignment = new EditFormsCartoUnitTree( );
        assignment.setIdConfig( nIdTask );
        assignment.setFieldValueForms( "value" );
        assignment.setFieldCartoLayer( "3" );
        assignment.setFieldUnittree( "unit" );
        return assignment;
    }
}
